/* Shared, testable forward/inverse kinematics for the stylized offline training arm.
 * Geometry values are educational visualization dimensions, not KUKA CAD/machine data.
 */
(function(root) {
  'use strict';

  const profiles = (root && root.WeldGuideRobotProfiles) ||
    (typeof module !== 'undefined' && module.exports ? require('./robot-profiles.js') : null);
  const profile = profiles && profiles.classicKR16;
  if (!profile) throw new Error('WeldGuideRobotProfiles.classicKR16 is required before robot-kinematics.js');
  const G = profile.visualGeometry;
  const PI = Math.PI;
  const DEG = PI / 180;
  const RAD = 180 / PI;

  const identity = () => new Float64Array([1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1]);
  const mul = (a,b) => {
    const out = new Float64Array(16);
    for (let c=0;c<4;c++) for (let r=0;r<4;r++) {
      out[c*4+r] = a[r]*b[c*4] + a[4+r]*b[c*4+1] + a[8+r]*b[c*4+2] + a[12+r]*b[c*4+3];
    }
    return out;
  };
  const tr = (x,y,z) => new Float64Array([1,0,0,0, 0,1,0,0, 0,0,1,0, x,y,z,1]);
  const rx = a => {
    const c=Math.cos(a),s=Math.sin(a);
    return new Float64Array([1,0,0,0, 0,c,s,0, 0,-s,c,0, 0,0,0,1]);
  };
  const ry = a => {
    const c=Math.cos(a),s=Math.sin(a);
    return new Float64Array([c,0,-s,0, 0,1,0,0, s,0,c,0, 0,0,0,1]);
  };
  const rz = a => {
    const c=Math.cos(a),s=Math.sin(a);
    return new Float64Array([c,s,0,0, -s,c,0,0, 0,0,1,0, 0,0,0,1]);
  };
  const chain = (base,...ops) => ops.reduce((matrix,op)=>mul(matrix,op),base);
  const wrapDeg = angle => ((angle+180)%360+360)%360-180;
  const clamp = (value,min,max) => Math.max(min,Math.min(max,value));

  function forward(angles) {
    const source = Array.isArray(angles) ? angles : profile.homeAxes;
    if (source.length !== 6 || !source.every(Number.isFinite)) {
      throw new TypeError('forward() needs six finite joint angles');
    }
    const a=source.map(value=>value*DEG);
    const base=ry(a[0]);
    const shoulder=chain(base,tr(0,G.shoulderHeightM,0),rz(a[1]));
    const elbow=chain(shoulder,tr(G.upperArmLengthM,0,0),rz(a[2]));
    const wrist4=chain(elbow,tr(G.forearmLengthM,0,0),rx(a[3]));
    const wrist5=chain(wrist4,tr(G.wrist4OffsetM,0,0),rz(a[4]));
    const wrist6=chain(wrist5,tr(G.wrist5OffsetM,0,0),rx(a[5]));
    const torch=chain(wrist6,tr(G.flangeOffsetM,0,0),rz(G.torchRotationZDeg*DEG));
    const tcp=mul(torch,tr(0,G.torchLengthM,0));

    // The scene uses Y-up coordinates. Convert into a right-handed KUKA-style XYZ basis:
    // KUKA X = scene X, KUKA Y = -scene Z, KUKA Z = scene Y.
    const basis=rx(PI/2);
    const kuka=mul(basis,mul(tcp,rx(-PI/2)));
    // KRL orientation convention: A about Z, B about Y, C about X (intrinsic Z-Y-X).
    const [A,B,C]=extractABC(kuka);
    const pose=[
      kuka[12]*1000,
      kuka[13]*1000,
      kuka[14]*1000,
      A,
      B,
      C
    ];
    const pointMm = matrix => [matrix[12]*1000,matrix[13]*1000,matrix[14]*1000];
    return {
      pose,
      jointPositionsScene: {
        base: pointMm(base),
        shoulder: pointMm(shoulder),
        elbow: pointMm(elbow),
        wrist4: pointMm(wrist4),
        wrist5: pointMm(wrist5),
        wrist6: pointMm(wrist6),
        tcp: pointMm(tcp)
      },
      scenePosition:[tcp[12]*1000,tcp[13]*1000,tcp[14]*1000],
      sceneMatrix:Array.from(tcp),
      kukaMatrix:Array.from(kuka),
      torchDirectionScene:[torch[4],torch[5],torch[6]]
    };
  }

  function rotationFromABC(pose) {
    const A=pose[3]*DEG,B=pose[4]*DEG,C=pose[5]*DEG;
    return mul(rz(A),mul(ry(B),rx(C)));
  }

  function extractABC(rotation) {
    const sy=Math.hypot(rotation[0],rotation[1]);
    const B=Math.atan2(-rotation[2],sy)*RAD;
    let A,C;
    if(sy>1e-8) {
      A=Math.atan2(rotation[1],rotation[0])*RAD;
      C=Math.atan2(rotation[6],rotation[10])*RAD;
    } else {
      // Euler A/C are not independently observable at B=±90°. Choose C=0
      // and preserve the equivalent rotation instead of amplifying numerical noise.
      A=Math.atan2(-rotation[4],rotation[5])*RAD;
      C=0;
    }
    return [wrapDeg(A),B,wrapDeg(C)];
  }

  // One instantaneous Cartesian JOG step in the selected reference frame.
  // WORLD and BASE share the virtual base-aligned frame until a real cell transform is supplied.
  function cartesianStep(pose,axis,delta,frame) {
    if(!Array.isArray(pose)||pose.length!==6||!pose.every(Number.isFinite))return null;
    if(!Number.isInteger(axis)||axis<1||axis>6||!Number.isFinite(delta))return null;
    const output=pose.slice();
    const reference=String(frame||'BASE').toUpperCase();
    const rotation=rotationFromABC(pose);
    if(axis<=3) {
      if(reference==='TOOL') {
        const column=axis-1;
        for(let row=0;row<3;row++)output[row]+=rotation[column*4+row]*delta;
      } else {
        output[axis-1]+=delta;
      }
      return output;
    }
    const increment=axis===4?rz(delta*DEG):axis===5?ry(delta*DEG):rx(delta*DEG);
    const nextRotation=reference==='TOOL'?mul(rotation,increment):mul(increment,rotation);
    output.splice(3,3,...extractABC(nextRotation));
    return output;
  }

  function solveLinear(matrix,vector) {
    const n=vector.length;
    const a=matrix.map((row,i)=>row.slice().concat([vector[i]]));
    for(let col=0;col<n;col++){
      let pivot=col;
      for(let row=col+1;row<n;row++){
        if(Math.abs(a[row][col])>Math.abs(a[pivot][col]))pivot=row;
      }
      if(Math.abs(a[pivot][col])<1e-10)return null;
      if(pivot!==col){const temp=a[pivot];a[pivot]=a[col];a[col]=temp;}
      const divisor=a[col][col];
      for(let j=col;j<=n;j++)a[col][j]/=divisor;
      for(let row=0;row<n;row++){
        if(row===col)continue;
        const factor=a[row][col];
        if(Math.abs(factor)<1e-14)continue;
        for(let j=col;j<=n;j++)a[row][j]-=factor*a[col][j];
      }
    }
    return a.map(row=>row[n]);
  }

  function inverse(targetPose,seedAxes,options) {
    if(!Array.isArray(targetPose)||targetPose.length!==6||!targetPose.every(Number.isFinite))return null;
    const settings=options||{};
    const ranges=profile.axisRanges;
    let q=(Array.isArray(seedAxes)&&seedAxes.length===6&&seedAxes.every(Number.isFinite)
      ? seedAxes : profile.homeAxes).map((v,i)=>clamp(v,ranges[i][0],ranges[i][1]));
    const orientationScale=Number.isFinite(settings.orientationWeightMmPerRad)?settings.orientationWeightMmPerRad:160;
    const toleranceMm=Number.isFinite(settings.positionToleranceMm)?settings.positionToleranceMm:0.8;
    const toleranceDeg=Number.isFinite(settings.orientationToleranceDeg)?settings.orientationToleranceDeg:1.0;
    const damping=Number.isFinite(settings.damping)?settings.damping:0.2;
    const maxIterations=Number.isInteger(settings.maxIterations)?settings.maxIterations:24;
    const diffDeg=0.05;
    const maxStepDeg=Number.isFinite(settings.maxStepDeg)?settings.maxStepDeg:4;

    const residual=(target,current)=>{
      const e=new Array(6);
      for(let i=0;i<3;i++)e[i]=target[i]-current[i];
      for(let i=3;i<6;i++)e[i]=wrapDeg(target[i]-current[i])*DEG*orientationScale;
      return e;
    };
    for(let iteration=0;iteration<maxIterations;iteration++){
      const current=forward(q).pose;
      const error=residual(targetPose,current);
      const positionError=Math.hypot(error[0],error[1],error[2]);
      const orientationError=Math.max(...error.slice(3).map(v=>Math.abs(v)/orientationScale*RAD));
      if(positionError<=toleranceMm&&orientationError<=toleranceDeg)return q;
      const jac=Array.from({length:6},()=>new Array(6).fill(0));
      for(let joint=0;joint<6;joint++){
        const probe=q.slice();
        probe[joint]=clamp(probe[joint]+diffDeg,ranges[joint][0],ranges[joint][1]);
        const deltaQ=probe[joint]-q[joint];
        if(Math.abs(deltaQ)<1e-9)continue;
        const pose=forward(probe).pose;
        for(let row=0;row<3;row++)jac[row][joint]=(pose[row]-current[row])/deltaQ;
        for(let row=3;row<6;row++)jac[row][joint]=wrapDeg(pose[row]-current[row])*DEG*orientationScale/deltaQ;
      }
      const normal=Array.from({length:6},()=>new Array(6).fill(0));
      const rhs=new Array(6).fill(0);
      for(let i=0;i<6;i++){
        for(let j=0;j<6;j++)for(let row=0;row<6;row++)normal[i][j]+=jac[row][i]*jac[row][j];
        normal[i][i]+=damping*damping;
        for(let row=0;row<6;row++)rhs[i]+=jac[row][i]*error[row];
      }
      const step=solveLinear(normal,rhs);
      if(!step||!step.every(Number.isFinite))return null;
      const scale=Math.max(1,...step.map(value=>Math.abs(value)/maxStepDeg));
      const next=q.map((value,i)=>clamp(value+step[i]/scale,ranges[i][0],ranges[i][1]));
      if(next.every((value,i)=>Math.abs(value-q[i])<1e-8))return null;
      q=next;
    }
    const last=forward(q).pose;
    const err=residual(targetPose,last);
    if(Math.hypot(err[0],err[1],err[2])<=toleranceMm*2&&Math.max(...err.slice(3).map(v=>Math.abs(v)/orientationScale*RAD))<=toleranceDeg*2)return q;
    return null;
  }

  const api={profile,forward,inverse,cartesianStep,wrapDeg};
  if(root)root.WeldGuideKinematics=api;
  if(typeof module!=='undefined'&&module.exports)module.exports=api;
})(typeof window!=='undefined'?window:null);
