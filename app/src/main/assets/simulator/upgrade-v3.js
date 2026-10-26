/* WeldGuide Pro v3.3 offline WebGL upgrade.
 * Training visualization only; not an engineering model or safety system.
 */
(() => {
  'use strict';
  if (window.__WGP_V33_BOOTED) return;
  const ROBOT_PROFILE = window.WeldGuideRobotProfiles && window.WeldGuideRobotProfiles.classicKR16;
  if (!ROBOT_PROFILE) {
    console.error('WeldGuide Pro: missing shared robot profile; WebGL scene was not started.');
    return;
  }
  const KINEMATICS = window.WeldGuideKinematics;
  if (!KINEMATICS) {
    console.error('WeldGuide Pro: missing shared kinematics module; WebGL scene was not started.');
    return;
  }
  const G = ROBOT_PROFILE.visualGeometry;
  window.__WGP_V33_BOOTED = true;

  const app = window.WeldGuideApp;
  const page = document.getElementById('page-simulator');
  if (!page) return;
  const state = app && app.state ? app.state : {
    axes: ROBOT_PROFILE.homeAxes.slice(), outputs: {1:false}, deadman:false,
    estop:false, drives:false, mode:'T1', ov:10
  };
  state.axes = Array.isArray(state.axes) ? state.axes : ROBOT_PROFILE.homeAxes.slice();
  state.outputs = state.outputs || {1:false};
  state.inputs = state.inputs || Object.fromEntries(Array.from({length:16}, (_, i) => [i + 1, false]));

  const css = [
    '.wgp33{--wg-bg:#101820;--wg-panel:#18232d;--wg-line:#2c3a47;--wg-ink:#e8eff4;--wg-muted:#9aaab7;--wg-orange:#ff8a22;margin:18px 0;background:var(--wg-panel);border:1px solid var(--wg-line);border-radius:16px;overflow:hidden;color:var(--wg-ink);box-shadow:0 10px 32px #0002}',
    '.wgp33 *{box-sizing:border-box}.wgp33 button{min-height:40px;border:1px solid #40505e;border-radius:9px;background:#263543;color:var(--wg-ink);padding:8px 12px;font:600 12px/1.2 system-ui,sans-serif;cursor:pointer}.wgp33 button:focus-visible{outline:2px solid var(--wg-orange);outline-offset:2px}.wgp33 button.active{border-color:var(--wg-orange);background:#57351e}.wgp33 button.danger{border-color:#d74b4b;background:#532729}.wgp33 button:disabled{opacity:.45;cursor:not-allowed}',
    '.wgp33-head{display:flex;align-items:center;justify-content:space-between;gap:12px;padding:14px 16px;border-bottom:1px solid var(--wg-line);flex-wrap:wrap}.wgp33-title{font-size:15px;font-weight:850;letter-spacing:.06em}.wgp33-sub{font-size:11px;color:var(--wg-muted);margin-top:4px}.wgp33-pill{font-size:10px;letter-spacing:.08em;border:1px solid #3d6356;color:#71e2ac;padding:5px 8px;border-radius:50px}',
    '.wgp33-layout{display:grid;grid-template-columns:minmax(0,1.6fr) minmax(250px,1fr);gap:12px;padding:12px}.wgp33-scene{min-width:0;background:#0e151b;border:1px solid #2b3944;border-radius:12px;overflow:hidden}.wgp33-viewbar{display:flex;gap:6px;flex-wrap:wrap;padding:10px;border-bottom:1px solid #28353f}.wgp33-viewbar button{min-height:35px;padding:7px 9px}.wgp33-canvaswrap{position:relative;min-height:290px;height:clamp(290px,38vw,460px)}.wgp33-canvas{display:block;width:100%;height:100%;touch-action:none;outline:none}.wgp33-scene-note{display:flex;justify-content:space-between;gap:8px;flex-wrap:wrap;font-size:10px;color:var(--wg-muted);padding:8px 10px;border-top:1px solid #28353f}.wgp33-statusdot{display:inline-block;width:7px;height:7px;border-radius:50%;background:#60db9d;margin-right:5px}.wgp33-side{display:grid;align-content:start;gap:10px;min-width:0}.wgp33-card{border:1px solid var(--wg-line);background:#1d2a35;border-radius:12px;padding:12px;min-width:0}.wgp33-card h3{font-size:11px;text-transform:uppercase;letter-spacing:.09em;color:#bbc8d2;margin:0 0 10px}.wgp33-axisgrid{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:6px}.wgp33-axis{background:#111b23;border:1px solid #293844;border-radius:8px;padding:8px 6px;text-align:center;min-width:0}.wgp33-axis small{display:block;color:#aab8c3;font-size:10px}.wgp33-axis .wgp33-axis-range{margin-top:3px;color:#8293a0;font-size:8px}.wgp33-axis b{display:block;font-size:14px;margin-top:3px;font-variant-numeric:tabular-nums}.wgp33-tcp{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:6px}.wgp33-tcp div{background:#111b23;padding:7px;border-radius:7px;min-width:0}.wgp33-tcp small{display:block;color:#9aabb9;font-size:9px}.wgp33-tcp b{display:block;font-size:12px;font-variant-numeric:tabular-nums;overflow-wrap:anywhere}.wgp33-deadman{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:6px}.wgp33-deadman button{padding:8px 4px;font-size:10px}.wgp33-state{font-size:10px;line-height:1.45;margin-top:9px;color:#b8c4ce}.wgp33-io{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:5px}.wgp33-io button{padding:6px 3px;min-height:44px;font-size:9px;background:#14212a}.wgp33-io button.active{background:#214937;border-color:#3fb37b}.wgp33-io b{display:block;margin-top:3px;font-size:9px}.wgp33-foot{padding:0 14px 13px;font-size:10px;color:#91a1ad;line-height:1.45}.wgp33-error{color:#ff9090}.wgp33-good{color:#7de4ad}@media(max-width:760px){.wgp33-layout{grid-template-columns:minmax(0,1fr)}.wgp33-canvaswrap{height:300px;min-height:260px}.wgp33-side{grid-template-columns:repeat(2,minmax(0,1fr))}.wgp33-side .wgp33-io-card{grid-column:1/-1}.wgp33-axisgrid{grid-template-columns:repeat(3,minmax(0,1fr))}}@media(max-width:420px){.wgp33-layout{padding:8px;gap:8px}.wgp33-side{grid-template-columns:minmax(0,1fr)}.wgp33-side .wgp33-io-card{grid-column:auto}.wgp33-canvaswrap{height:260px}.wgp33-head{padding:12px}.wgp33-viewbar{gap:5px;padding:7px}.wgp33-viewbar button{flex:1 1 auto}}'
  ].join('');
  const style = document.createElement('style');
  style.textContent = css;
  document.head.appendChild(style);

  const host = document.createElement('section');
  host.className = 'wgp33';
  host.setAttribute('aria-label', 'Улучшенная 3D-сцена WeldGuide Pro');
  host.innerHTML = [
    '<div class="wgp33-head"><div><div class="wgp33-title">3D CELL VIEW · WELDGUIDE PRO</div><div class="wgp33-sub">Процедурный 6-осевой манипулятор · локальная сцена · без сети</div></div><span class="wgp33-pill">OFFLINE / TRAINING</span></div>',
    '<div class="wgp33-layout">',
      '<div class="wgp33-scene">',
        '<div class="wgp33-viewbar" aria-label="Управление камерой">',
          '<button type="button" data-wg-cam="front">Спереди</button><button type="button" data-wg-cam="side">Сбоку</button><button type="button" data-wg-cam="iso" class="active">Изометрия</button><button type="button" data-wg-cam="up">Сверху</button><button type="button" data-wg-cam="in">＋</button><button type="button" data-wg-cam="out">−</button><button type="button" data-wg-cam="reset">Сброс</button>',
        '</div>',
        '<div class="wgp33-canvaswrap"><canvas class="wgp33-canvas" id="wgp33Canvas" tabindex="0" aria-label="3D модель робота. Один палец вращает сцену, два пальца меняют масштаб; мышь поддерживает перетаскивание и колесо."></canvas></div>',
        '<div class="wgp33-scene-note"><span><i class="wgp33-statusdot"></i><span id="wgp33RenderStatus">WebGL: запуск…</span></span><span id="wgp33WeldStatus">Учебная дуга: OUT[3] = FALSE</span></div>',
      '</div>',
      '<div class="wgp33-side">',
        '<div class="wgp33-card"><h3>Оси A1–A6 · пределы профиля KR 16</h3><div class="wgp33-axisgrid" id="wgp33Axes"></div></div>',
        '<div class="wgp33-card"><h3>TCP · учебный FK, мм / градусы</h3><div class="wgp33-tcp" id="wgp33Tcp"></div><div class="wgp33-state" id="wgp33Collision">Геометрические ограничения: учебная проверка</div></div>',
        '<div class="wgp33-card"><h3>Разрешение движения · deadman</h3><div class="wgp33-deadman"><button type="button" data-wg-deadman="0" class="active">0 · Отпущено</button><button type="button" data-wg-deadman="1">1 · Разрешение</button><button type="button" data-wg-deadman="2" class="danger">2 · E-STOP</button></div><div class="wgp33-state" id="wgp33DeadmanState">Положение 0: ручное перемещение запрещено.</div></div>',
        '<div class="wgp33-card wgp33-io-card"><h3>Виртуальные датчики $IN[1..16]</h3><div class="wgp33-io" id="wgp33Inputs"></div><div class="wgp33-state">Переключатели для учебного состояния. Самостоятельно не подключены к физическим I/O робота.</div></div>',
      '</div>',
    '</div>',
    '<div class="wgp33-foot">Модель, длины звеньев, FK и проверки зоны являются учебным приближением, а не заводскими данными KR 16/KR 210. WebGL работает локально; сеть и CDN не используются.</div>'
  ].join('');

  const heading = page.querySelector('.page-heading');
  if (heading && heading.parentNode) heading.parentNode.insertBefore(host, heading.nextSibling);
  else page.insertBefore(host, page.firstChild);

  const $ = (id) => document.getElementById(id);
  const canvas = $('wgp33Canvas');
  const gl = canvas && canvas.getContext('webgl', {antialias:true, alpha:false, depth:true, powerPreference:'low-power'});
  let failed = !gl;
  let program = null, meshes = {}, buffers = [];
  let yaw = -Math.PI / 4, pitch = 0.32, radius = 4.2, dragging = false, lastX = 0, lastY = 0;
  let frameId = 0, lastUi = 0, sceneVisible = true;
  const d2r = (v) => v * Math.PI / 180;
  const clamp = (v, lo, hi) => Math.max(lo, Math.min(hi, v));
  const I4 = () => new Float32Array([1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1]);
  const mul = (a,b) => {
    const o = new Float32Array(16);
    for (let c=0;c<4;c++) for (let r=0;r<4;r++) o[c*4+r]=a[r]*b[c*4]+a[4+r]*b[c*4+1]+a[8+r]*b[c*4+2]+a[12+r]*b[c*4+3];
    return o;
  };
  const tr = (x,y,z) => new Float32Array([1,0,0,0,0,1,0,0,0,0,1,0,x,y,z,1]);
  const sc = (x,y,z) => new Float32Array([x,0,0,0,0,y,0,0,0,0,z,0,0,0,0,1]);
  const rx = (a) => {const c=Math.cos(a),s=Math.sin(a);return new Float32Array([1,0,0,0,0,c,s,0,0,-s,c,0,0,0,0,1]);};
  const ry = (a) => {const c=Math.cos(a),s=Math.sin(a);return new Float32Array([c,0,-s,0,0,1,0,0,s,0,c,0,0,0,0,1]);};
  const rz = (a) => {const c=Math.cos(a),s=Math.sin(a);return new Float32Array([c,s,0,0,-s,c,0,0,0,0,1,0,0,0,0,1]);};
  const chain = (base, ...ops) => ops.reduce((m, op) => mul(m, op), base);
  const vecSub = (a,b) => [a[0]-b[0],a[1]-b[1],a[2]-b[2]];
  const dot = (a,b) => a[0]*b[0]+a[1]*b[1]+a[2]*b[2];
  const cross = (a,b) => [a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]];
  const norm = (a) => {const n=Math.hypot(a[0],a[1],a[2])||1;return [a[0]/n,a[1]/n,a[2]/n];};
  function perspective(fovy,aspect,near,far){const f=1/Math.tan(fovy/2),out=new Float32Array(16);out[0]=f/aspect;out[5]=f;out[10]=(far+near)/(near-far);out[11]=-1;out[14]=2*far*near/(near-far);return out;}
  function lookAt(eye,center,up){const z=norm(vecSub(eye,center)),x=norm(cross(up,z)),y=cross(z,x);return new Float32Array([x[0],y[0],z[0],0,x[1],y[1],z[1],0,x[2],y[2],z[2],0,-dot(x,eye),-dot(y,eye),-dot(z,eye),1]);}
  function shader(type,source){const sh=gl.createShader(type);gl.shaderSource(sh,source);gl.compileShader(sh);if(!gl.getShaderParameter(sh,gl.COMPILE_STATUS))throw new Error(gl.getShaderInfoLog(sh)||'Shader compile failed');return sh;}
  function createProgram(){const vs=shader(gl.VERTEX_SHADER,'attribute vec3 aPosition; attribute vec3 aNormal; uniform mat4 uMvp; uniform mat4 uModel; varying vec3 vNormal; varying vec3 vWorld; void main(){vec4 p=uModel*vec4(aPosition,1.0);vWorld=p.xyz;vNormal=mat3(uModel)*aNormal;gl_Position=uMvp*vec4(aPosition,1.0);}');const fs=shader(gl.FRAGMENT_SHADER,'precision mediump float; uniform vec3 uColor; uniform float uGlow; varying vec3 vNormal; varying vec3 vWorld; void main(){vec3 n=normalize(vNormal);vec3 light=normalize(vec3(-0.45,0.85,0.35));vec3 viewDir=normalize(vec3(0.0,1.8,4.2)-vWorld);float diff=max(dot(n,light),0.0);float fill=max(dot(n,normalize(vec3(0.3,0.15,-0.8))),0.0);float lit=0.25+0.58*diff+0.20*fill;float spec=pow(max(dot(reflect(-light,n),viewDir),0.0),22.0)*0.18;float rim=pow(1.0-max(dot(n,viewDir),0.0),2.0)*0.11;vec3 c=uColor*lit+vec3(spec)+uColor*(uGlow+rim);float fog=clamp((length(vWorld.xz)-3.0)/8.0,0.0,0.28);c=mix(c,vec3(0.06,0.09,0.12),fog);gl_FragColor=vec4(c,1.0);}');program=gl.createProgram();gl.attachShader(program,vs);gl.attachShader(program,fs);gl.linkProgram(program);if(!gl.getProgramParameter(program,gl.LINK_STATUS))throw new Error(gl.getProgramInfoLog(program)||'Program link failed');gl.useProgram(program);program.aPosition=gl.getAttribLocation(program,'aPosition');program.aNormal=gl.getAttribLocation(program,'aNormal');program.uMvp=gl.getUniformLocation(program,'uMvp');program.uModel=gl.getUniformLocation(program,'uModel');program.uColor=gl.getUniformLocation(program,'uColor');program.uGlow=gl.getUniformLocation(program,'uGlow');}
  function meshData(pos,normals){return {pos:new Float32Array(pos),normals:new Float32Array(normals),count:pos.length/3};}
  function cubeMesh(){const p=[],n=[];const faces=[[[1,0,0],[[.5,-.5,-.5],[.5,.5,-.5],[.5,.5,.5],[.5,-.5,.5]]],[[-1,0,0],[[-.5,-.5,.5],[-.5,.5,.5],[-.5,.5,-.5],[-.5,-.5,-.5]]],[[0,1,0],[[-.5,.5,-.5],[-.5,.5,.5],[.5,.5,.5],[.5,.5,-.5]]],[[0,-1,0],[[-.5,-.5,.5],[-.5,-.5,-.5],[.5,-.5,-.5],[.5,-.5,.5]]],[[0,0,1],[[-.5,-.5,.5],[.5,-.5,.5],[.5,.5,.5],[-.5,.5,.5]]],[[0,0,-1],[[.5,-.5,-.5],[-.5,-.5,-.5],[-.5,.5,-.5],[.5,.5,-.5]]]];for(const f of faces){const q=f[1],nn=f[0];for(const i of [0,1,2,0,2,3]){p.push(...q[i]);n.push(...nn);}}return meshData(p,n);}
  function cylinderMesh(segments=20){const p=[],n=[];for(let i=0;i<segments;i++){const a=i*2*Math.PI/segments,b=(i+1)*2*Math.PI/segments,ax=Math.cos(a),az=Math.sin(a),bx=Math.cos(b),bz=Math.sin(b);p.push(ax,-.5,az,bx,-.5,bz,bx,.5,bz,ax,-.5,az,bx,.5,bz,ax,.5,az);n.push(ax,0,az,bx,0,bz,bx,0,bz,ax,0,az,bx,0,bz,ax,0,az);p.push(0,.5,0,bx,.5,bz,ax,.5,az,0,-.5,0,ax,-.5,az,bx,-.5,bz);for(let k=0;k<6;k++)n.push(0,1,0);for(let k=0;k<6;k++)n.push(0,-1,0);}return meshData(p,n);}
  function sphereMesh(lat=10,lon=16){const p=[],n=[];for(let y=0;y<lat;y++){const t0=y*Math.PI/lat,t1=(y+1)*Math.PI/lat;for(let x=0;x<lon;x++){const p0=x*2*Math.PI/lon,p1=(x+1)*2*Math.PI/lon;const v=[[Math.sin(t0)*Math.cos(p0),Math.cos(t0),Math.sin(t0)*Math.sin(p0)],[Math.sin(t1)*Math.cos(p0),Math.cos(t1),Math.sin(t1)*Math.sin(p0)],[Math.sin(t1)*Math.cos(p1),Math.cos(t1),Math.sin(t1)*Math.sin(p1)],[Math.sin(t0)*Math.cos(p1),Math.cos(t0),Math.sin(t0)*Math.sin(p1)]];for(const i of [0,1,2,0,2,3]){p.push(...v[i]);n.push(...v[i]);}}}return meshData(p,n);}
  function uploadMesh(data){const pb=gl.createBuffer(),nb=gl.createBuffer();buffers.push(pb,nb);gl.bindBuffer(gl.ARRAY_BUFFER,pb);gl.bufferData(gl.ARRAY_BUFFER,data.pos,gl.STATIC_DRAW);gl.bindBuffer(gl.ARRAY_BUFFER,nb);gl.bufferData(gl.ARRAY_BUFFER,data.normals,gl.STATIC_DRAW);return {pb,nb,count:data.count};}
  function init(){createProgram();meshes.cube=uploadMesh(cubeMesh());meshes.cylinder=uploadMesh(cylinderMesh());meshes.sphere=uploadMesh(sphereMesh());gl.enable(gl.DEPTH_TEST);gl.depthFunc(gl.LEQUAL);gl.enable(gl.CULL_FACE);gl.cullFace(gl.BACK);gl.clearColor(.035,.055,.075,1);}
  function draw(mesh,model,color,glow=0){const mvp=mul(viewProj,model);gl.bindBuffer(gl.ARRAY_BUFFER,mesh.pb);gl.enableVertexAttribArray(program.aPosition);gl.vertexAttribPointer(program.aPosition,3,gl.FLOAT,false,0,0);gl.bindBuffer(gl.ARRAY_BUFFER,mesh.nb);gl.enableVertexAttribArray(program.aNormal);gl.vertexAttribPointer(program.aNormal,3,gl.FLOAT,false,0,0);gl.uniformMatrix4fv(program.uMvp,false,mvp);gl.uniformMatrix4fv(program.uModel,false,model);gl.uniform3fv(program.uColor,new Float32Array(color));gl.uniform1f(program.uGlow,glow);gl.drawArrays(gl.TRIANGLES,0,mesh.count);}
  function box(parent,x,y,z,sx,sy,sz,color,rot){let m=chain(parent,tr(x,y,z));if(rot)m=mul(m,rot);draw(meshes.cube,mul(m,sc(sx,sy,sz)),color);}
  function cyl(parent,x,y,z,sx,sy,sz,color){draw(meshes.cylinder,chain(parent,tr(x,y,z),sc(sx,sy,sz)),color);}
  function tubeX(parent,x,y,z,radius,length,color){draw(meshes.cylinder,chain(parent,tr(x,y,z),rz(-Math.PI/2),sc(radius,length,radius)),color);}
  function tubeZ(parent,x,y,z,radius,length,color){draw(meshes.cylinder,chain(parent,tr(x,y,z),rx(Math.PI/2),sc(radius,length,radius)),color);}
  function ball(parent,x,y,z,s,color){draw(meshes.sphere,chain(parent,tr(x,y,z),sc(s,s,s)),color);}
  let viewProj=I4();
  // Visual joint state is interpolated between controller ticks to keep motion smooth on phones.
  let visualAxes=(state.axes||ROBOT_PROFILE.homeAxes).slice(0,6).map(v=>Number(v)||0);
  let lastFrameTime=0;
  const orange=[1.0,.32,.045], orangeLight=[1.0,.48,.09], metal=[.45,.53,.58], darkMetal=[.19,.25,.30], black=[.08,.11,.14], tableColor=[.28,.34,.38], steel=[.48,.57,.61], blue=[.19,.37,.49], seamColor=[.22,.95,.52];
  function buildScene(now){
    const a=(visualAxes||state.axes||ROBOT_PROFILE.homeAxes).map(v=>d2r(Number(v)||0));
    // Floor, cell table, workpiece, clamps and seam.
    box(I4(),0,-.24,0,4.4,.12,3.5,[.10,.14,.17]);
    // Painted safety-cell boundary and a restrained four-post guard frame.
    for(const x of [-1.95,1.95])for(const z of [-1.42,1.42]){
      cyl(I4(),x,.57,z,.035,1.50,.035,black);
      cyl(I4(),x,.94,z,.039,.17,.039,[.95,.57,.07]);
      cyl(I4(),x,.59,z,.039,.17,.039,[.95,.57,.07]);
      cyl(I4(),x,.24,z,.039,.17,.039,[.95,.57,.07]);
    }
    box(I4(),0,1.31,-1.42,3.95,.055,.055,[.30,.37,.41]);
    box(I4(),0,1.31,1.42,3.95,.055,.055,[.30,.37,.41]);
    box(I4(),-1.95,1.31,0,.055,.055,2.84,[.30,.37,.41]);
    box(I4(),1.95,1.31,0,.055,.055,2.84,[.30,.37,.41]);
    box(I4(),0,-.03,0,2.7,.18,1.9,tableColor);
    // Heavy table legs and cross members under the fixture.
    for(const x of [-1.05,1.05])for(const z of [-.68,.68]){
      box(I4(),x,-.14,z,.11,.22,.11,[.16,.21,.25]);
      box(I4(),x,-.245,z,.19,.035,.19,[.31,.38,.42]);
    }
    box(I4(),0,-.16,-.68,2.1,.06,.07,[.19,.25,.29]);
    box(I4(),0,-.16,.68,2.1,.06,.07,[.19,.25,.29]);
    for(let x=-1.1;x<=1.11;x+=.22)box(I4(),x,.065,0,.012,.006,1.78,[.38,.47,.51]);
    for(let z=-.8;z<=.81;z+=.22)box(I4(),0,.065,z,2.55,.006,.012,[.38,.47,.51]);
    // Two machined coupons with a visible root gap and a centered weld seam.
    box(I4(),.68,.075,.2,.88,.07,.62,[.18,.23,.27]);
    box(I4(),.475,.132,.2,.38,.075,.54,[.42,.49,.54]);
    box(I4(),.875,.132,.2,.38,.075,.54,[.50,.56,.60]);
    box(I4(),.475,.171,.2,.34,.008,.47,[.61,.66,.69]);
    box(I4(),.875,.171,.2,.34,.008,.47,[.67,.71,.73]);
    // Machined clamp feet, screw heads, and short hold-down jaws.
    for(const p of [[.28,.13,-.04],[1.08,.13,-.04],[.28,.13,.44],[1.08,.13,.44]]){
      box(I4(),p[0],p[1],p[2],.13,.14,.10,blue);
      box(I4(),p[0],p[1]+.08,p[2]+.015,.18,.035,.07,[.31,.39,.44]);
      cyl(I4(),p[0],p[1]+.105,p[2]-.01,.025,.018,.025,steel);
      box(I4(),p[0],p[1]+.13,p[2]-.015,.13,.025,.04,[.22,.29,.34]);
    }
    // Small table-mounted status beacon.
    cyl(I4(),1.18,.30,-.55,.028,.42,.028,black);
    cyl(I4(),1.18,.53,-.55,.052,.08,.052,[.18,.22,.24]);
    cyl(I4(),1.18,.62,-.55,.045,.09,.045,[.12,.66,.34]);
    cyl(I4(),1.18,.72,-.55,.045,.09,.045,[.95,.61,.12]);
    cyl(I4(),1.18,.82,-.55,.045,.09,.045,[.82,.16,.13]);
    // Neutral steel seam; active weld adds a warm bead and sparks.
    for(let z=-.035;z<=.436;z+=.024)box(I4(),.675,.181,z,.008,.003,.010,[.37,.44,.48]);
    const base=chain(I4(),tr(-.85,.0,-.18),ry(a[0]));
    cyl(base,0,.20,0,.30,.40,.30,black);
    cyl(base,0,.42,0,.25,.10,.25,metal);
    cyl(base,0,.52,0,.22,.15,.22,orange);
    cyl(base,0,.60,0,.17,.04,.17,darkMetal);
    // Eight small fasteners on the upper base ring.
    for(let k=0;k<8;k++){const q=k*Math.PI/4;ball(base,.205*Math.cos(q),.60,.205*Math.sin(q),.018,steel);}
    const shoulder=chain(base,tr(0,G.shoulderHeightM,0),rz(a[1]));
    ball(shoulder,0,0,0,.25,orangeLight);
    cyl(shoulder,.02,0,0,.18,.19,.18,darkMetal);
    tubeX(shoulder,.02,0,0,.105,.20,metal);
    box(shoulder,.29,0,0,.62,.23,.27,orange);
    box(shoulder,.34,.09,0,.40,.035,.28,orangeLight);
    // Raised black covers and fasteners on the shoulder casting.
    box(shoulder,.30,-.12,.075,.43,.035,.105,[.13,.18,.22]);
    for(const x of [.12,.28,.44])for(const z of [-.045,.11])ball(shoulder,x,-.142,z,.012,steel);
    cyl(shoulder,.61,0,0,.17,.18,.17,metal);
    tubeX(shoulder,.61,0,0,.115,.20,darkMetal);
    const elbow=chain(shoulder,tr(G.upperArmLengthM,0,0),rz(a[2]));
    ball(elbow,0,0,0,.19,orange);
    tubeX(elbow,0,0,0,.105,.20,metal);
    box(elbow,.265,0,0,.55,.17,.20,orange);
    box(elbow,.25,.07,0,.38,.025,.19,orangeLight);
    // Twin corrugated cable guides running along the forearm housing.
    box(elbow,.27,-.102,.105,.48,.026,.032,black);
    box(elbow,.27,-.102,-.105,.48,.026,.032,black);
    for(let k=0;k<9;k++){
      const x=.045+k*.056;
      box(elbow,x,-.116,.105,.012,.037,.043,[.28,.33,.36]);
      box(elbow,x,-.116,-.105,.012,.037,.043,[.28,.33,.36]);
    }
    cyl(elbow,.53,0,0,.13,.15,.13,darkMetal);
    tubeX(elbow,.53,0,0,.085,.16,steel);
    const wrist4=chain(elbow,tr(G.forearmLengthM,0,0),rx(a[3]));
    ball(wrist4,0,0,0,.145,metal);
    tubeX(wrist4,0,0,0,.10,.18,darkMetal);
    const wrist5=chain(wrist4,tr(G.wrist4OffsetM,0,0),rz(a[4]));
    box(wrist5,.15,0,0,.28,.13,.14,darkMetal);
    box(wrist5,.15,.071,0,.20,.014,.09,[.31,.38,.42]);
    for(let k=0;k<6;k++){const q=k*Math.PI/3;ball(wrist5,.30,.08*Math.cos(q),.08*Math.sin(q),.012,steel);}
    ball(wrist5,.30,0,0,.12,orangeLight);
    const wrist6=chain(wrist5,tr(G.wrist5OffsetM,0,0),rx(a[5]));
    cyl(wrist6,.055,0,0,.13,.14,.13,steel);
    tubeX(wrist6,.055,0,0,.10,.18,darkMetal);
    const torch=chain(wrist6,tr(G.flangeOffsetM,0,0),rz(d2r(G.torchRotationZDeg)));
    cyl(torch,0,.16,0,.061,.32,.061,darkMetal);
    cyl(torch,0,.25,0,.068,.05,.068,[.40,.44,.47]);
    cyl(torch,0,.31,0,.045,.08,.045,steel);
    cyl(torch,0,.35,0,.031,.04,.031,[.75,.49,.20]);
    cyl(torch,0,.39,0,.023,.06,.023,[.67,.72,.74]);
    // TCP is the actual torch-tip transform: flange offset, torch rotation, then torch length.
    const tcp=chain(torch,tr(0,G.torchLengthM,0));
    ball(tcp,0,0,0,.035,orangeLight);
    const welding=!!(state.outputs && (state.outputs[3]===true || state.outputs['3']===true));
    if(welding){
      cyl(tcp,0,-.03,0,.020,.07,.020,[1,.83,.2]);
      // Animated metal droplets and short sparks around the tip.
      for(let i=0;i<10;i++){
        const phase=((now*.0018+i*.137)%1);
        const angle=i*2.399;
        const spread=.022+phase*.13;
        const dx=Math.cos(angle)*spread,dz=Math.sin(angle)*spread;
        const dy=-.02-phase*.20;
        ball(tcp,dx,dy,dz,.008+(1-phase)*.008,i%3===0?[1,.24,.025]:[1,.73,.12]);
      }
      // A short glowing bead on the coupon joint while the virtual arc is active.
      for(let z=-.02;z<=.40;z+=.035)box(I4(),.675,.187,z,.009,.006,.012,[1,.40,.07],ry(now*.0004));
      $('wgp33WeldStatus').textContent='Учебная дуга: OUT[3] = TRUE';
      $('wgp33WeldStatus').classList.add('wgp33-good');
    }else{
      $('wgp33WeldStatus').textContent='Учебная дуга: OUT[3] = FALSE';
      $('wgp33WeldStatus').classList.remove('wgp33-good');
    }
  }
  // Forward pose uses the same transform chain and link lengths as buildScene, so telemetry follows the visible TCP instead of a different DH approximation.
  // KR 16 (classic / KR C2) reference software ranges, in degrees; not a safety limit for an arbitrary robot.
  const axisRanges=ROBOT_PROFILE.axisRanges;
  function fk(axes){return KINEMATICS.forward(axes||ROBOT_PROFILE.homeAxes).pose;}
  function updateTelemetry(){const vals=(visualAxes||state.axes||ROBOT_PROFILE.homeAxes).slice(0,6);$('wgp33Axes').innerHTML=vals.map((v,i)=>'<div class="wgp33-axis"><small>A'+(i+1)+'</small><b>'+Number(v).toFixed(1)+'°</b><small class="wgp33-axis-range">'+axisRanges[i][0]+'° … '+(axisRanges[i][1]>0?'+':'')+axisRanges[i][1]+'°</small></div>').join('');const p=fk(vals),labels=['X','Y','Z','A','B','C'];$('wgp33Tcp').innerHTML=p.map((v,i)=>'<div><small>'+labels[i]+'</small><b>'+Number(v).toFixed(1)+(i<3?' mm':'°')+'</b></div>').join('');const tcp=p.slice(0,3),outsideEnvelope=Math.hypot(tcp[0],tcp[1],tcp[2])>2300,badAxis=vals.findIndex((v,i)=>v<axisRanges[i][0]-0.01||v>axisRanges[i][1]+0.01),bad=(!p.every(Number.isFinite)||outsideEnvelope||badAxis!==-1);$('wgp33Collision').textContent=badAxis!==-1?'Учебный профиль: A'+(badAxis+1)+' вне диапазона.':bad?'Проверка зоны: TCP вне радиуса учебной модели.':'TCP в учебном диапазоне; столкновения звеньев не рассчитываются.';$('wgp33Collision').classList.toggle('wgp33-error',bad);const d=Number(state.deadmanPos|| (state.deadman ? 1 : 0)),e=!!state.estop;const el=$('wgp33DeadmanState');el.textContent=e?'E-STOP активен: приводы заблокированы.':d?'Положение 1: виртуальное разрешение удерживается, пока кнопка нажата.':'Положение 0: ручное перемещение запрещено.';el.classList.toggle('wgp33-good',d===1&&!e);el.classList.toggle('wgp33-error',e);}
  function resize(){if(!canvas||!gl)return;const rect=canvas.getBoundingClientRect(),dpr=Math.min(window.devicePixelRatio||1,1.5),w=Math.max(2,Math.floor(rect.width*dpr)),h=Math.max(2,Math.floor(rect.height*dpr));if(canvas.width!==w||canvas.height!==h){canvas.width=w;canvas.height=h;gl.viewport(0,0,w,h);}}
  function render(now){if(failed||!gl)return;resize();const t=Number(now)||0,dt=lastFrameTime?clamp(t-lastFrameTime,0,80):16;lastFrameTime=t;const target=(state.axes||ROBOT_PROFILE.homeAxes).slice(0,6);const blend=1-Math.exp(-dt/48);for(let i=0;i<6;i++){const n=Number(target[i]);if(Number.isFinite(n))visualAxes[i]+=(n-visualAxes[i])*blend;}const aspect=canvas.width/Math.max(1,canvas.height),eye=[radius*Math.cos(pitch)*Math.sin(yaw),.65+radius*Math.sin(pitch),radius*Math.cos(pitch)*Math.cos(yaw)];viewProj=mul(perspective(Math.PI/3,aspect,.05,30),lookAt(eye,[0,.45,0],[0,1,0]));gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT);gl.useProgram(program);buildScene(t);if(t-lastUi>120){updateTelemetry();lastUi=t;}}
  function loop(now){
    frameId=0;
    if(failed||!gl||document.hidden||!sceneVisible)return;
    try{
      render(now||0);
    }catch(err){
      failed=true;
      $('wgp33RenderStatus').textContent='Ошибка 3D-сцены: '+String(err.message||err);
      $('wgp33RenderStatus').classList.add('wgp33-error');
      return;
    }
    if(!failed&&!document.hidden&&sceneVisible)frameId=requestAnimationFrame(loop);
  }
  function setCamera(which){if(which==='left')yaw-=.18;else if(which==='right')yaw+=.18;else if(which==='up'||which==='top')pitch=1.42;else if(which==='down')pitch=clamp(pitch-.12,-.05,1.45);else if(which==='in')radius=clamp(radius-.35,2.1,9);else if(which==='out')radius=clamp(radius+.35,2.1,9);else if(which==='front'){yaw=0;pitch=.25;radius=4.2;}else if(which==='side'){yaw=Math.PI/2;pitch=.25;radius=4.2;}else if(which==='reset'){yaw=-Math.PI/4;pitch=.32;radius=4.2;}else if(which==='iso'){yaw=-Math.PI/4;pitch=.32;radius=4.2;}}
  host.querySelectorAll('[data-wg-cam]').forEach(b=>b.addEventListener('click',()=>{setCamera(b.dataset.wgCam==='in'?'in':b.dataset.wgCam==='out'?'out':b.dataset.wgCam);host.querySelectorAll('[data-wg-cam]').forEach(x=>x.classList.toggle('active',x===b));}));
  const activePointers=new Map();
  let pinchDistance=0;
  const getPinchDistance=()=>{const pts=Array.from(activePointers.values());if(pts.length<2)return 0;return Math.hypot(pts[0].x-pts[1].x,pts[0].y-pts[1].y);};
  canvas.addEventListener('pointerdown',e=>{try{canvas.setPointerCapture(e.pointerId);}catch(_){}activePointers.set(e.pointerId,{x:e.clientX,y:e.clientY});if(activePointers.size===1){dragging=true;lastX=e.clientX;lastY=e.clientY;}else{dragging=false;pinchDistance=getPinchDistance();}});
  canvas.addEventListener('pointermove',e=>{const previous=activePointers.get(e.pointerId);if(!previous)return;const dx=e.clientX-previous.x,dy=e.clientY-previous.y;activePointers.set(e.pointerId,{x:e.clientX,y:e.clientY});if(activePointers.size===1){yaw-=dx*.008;pitch=clamp(pitch+dy*.006,-.05,1.45);lastX=e.clientX;lastY=e.clientY;}else{const nextDistance=getPinchDistance();if(pinchDistance>0&&nextDistance>0)radius=clamp(radius+(pinchDistance-nextDistance)*.009,2.1,9);pinchDistance=nextDistance;}});
  const releasePointer=e=>{activePointers.delete(e.pointerId);if(activePointers.size===1){const remaining=Array.from(activePointers.values())[0];lastX=remaining.x;lastY=remaining.y;dragging=true;}else{dragging=false;}pinchDistance=activePointers.size>=2?getPinchDistance():0;};
  canvas.addEventListener('pointerup',releasePointer);canvas.addEventListener('pointercancel',releasePointer);canvas.addEventListener('lostpointercapture',releasePointer);
  canvas.addEventListener('wheel',e=>{e.preventDefault();radius=clamp(radius+Math.sign(e.deltaY)*.25,2.1,9);},{passive:false});
  const deadmanButtons=Array.from(host.querySelectorAll('[data-wg-deadman]'));
  const deadmanHoldButton=host.querySelector('[data-wg-deadman="1"]');
  let deadmanInput=null;
  function syncDeadmanUI(){
    const active=state.estop?2:(state.deadman?1:0);
    deadmanButtons.forEach(button=>{
      const pos=Number(button.dataset.wgDeadman);
      button.classList.toggle('active',pos===active);
      button.setAttribute('aria-pressed',String(pos===1&&!!state.deadman));
    });
    if(app&&app.render)app.render();
    updateTelemetry();
  }
  function setDeadmanHeld(held,announce){
    if(held&&state.estop){
      if(announce&&app&&app.addMessage)app.addMessage('1025','Разрешение недоступно: сначала сбрось учебный E-STOP.','error');
      state.deadman=false;
      state.deadmanPos=0;
      if(app&&app.stopJog)app.stopJog();
      syncDeadmanUI();
      return false;
    }
    state.deadman=!!held;
    state.deadmanPos=held?1:0;
    if(!held&&app&&app.stopJog)app.stopJog();
    syncDeadmanUI();
    return true;
  }
  deadmanHoldButton.addEventListener('pointerdown',event=>{
    event.preventDefault();
    if(deadmanInput)return;
    if(state.estop){setDeadmanHeld(true,true);return;}
    deadmanInput={kind:'pointer',id:event.pointerId};
    try{deadmanHoldButton.setPointerCapture(event.pointerId);}catch(_){}
    setDeadmanHeld(true,false);
  });
  const releaseDeadmanPointer=event=>{
    if(!deadmanInput||deadmanInput.kind!=='pointer'||deadmanInput.id!==event.pointerId)return;
    deadmanInput=null;
    setDeadmanHeld(false,false);
  };
  deadmanHoldButton.addEventListener('pointerup',releaseDeadmanPointer);
  deadmanHoldButton.addEventListener('pointercancel',releaseDeadmanPointer);
  deadmanHoldButton.addEventListener('lostpointercapture',releaseDeadmanPointer);
  deadmanHoldButton.addEventListener('keydown',event=>{
    if((event.key===' '||event.key==='Enter')&&!event.repeat){
      event.preventDefault();
      if(deadmanInput)return;
      deadmanInput={kind:'keyboard',key:event.key};
      setDeadmanHeld(true,true);
    }
  });
  deadmanHoldButton.addEventListener('keyup',event=>{
    if(deadmanInput&&deadmanInput.kind==='keyboard'&&deadmanInput.key===event.key){
      event.preventDefault();
      deadmanInput=null;
      setDeadmanHeld(false,false);
    }
  });
  host.querySelector('[data-wg-deadman="0"]').addEventListener('click',()=>{
    deadmanInput=null;
    setDeadmanHeld(false,false);
  });
  host.querySelector('[data-wg-deadman="2"]').addEventListener('click',()=>{
    deadmanInput=null;
    setDeadmanHeld(false,false);
    if(!state.estop&&app&&app.emergencyStop)app.emergencyStop();
    else{state.estop=true;state.drives=false;state.deadman=false;state.deadmanPos=0;}
    if(app&&app.addMessage)app.addMessage('1025','Положение 2: учебный E-STOP, приводы выключены.','error');
    syncDeadmanUI();
  });
  window.addEventListener('blur',()=>{
    if(deadmanInput){deadmanInput=null;setDeadmanHeld(false,false);}
  });
  function renderInputs(){const box=$('wgp33Inputs');box.innerHTML='';for(let n=1;n<=16;n++){const b=document.createElement('button');b.type='button';b.className=state.inputs[n]?'active':'';b.setAttribute('aria-pressed',String(!!state.inputs[n]));b.innerHTML='<span>$IN['+n+']</span><b>'+(state.inputs[n]?'TRUE':'FALSE')+'</b>';b.addEventListener('click',()=>{state.inputs[n]=!state.inputs[n];renderInputs();window.dispatchEvent(new CustomEvent('weldguide:inputschange',{detail:{number:n,value:state.inputs[n]}}));if(app&&app.render)app.render();if(app&&app.footer)app.footer('$IN['+n+'] = '+(state.inputs[n]?'TRUE':'FALSE')+' (учебный вход)');});box.appendChild(b);}}
  renderInputs();
  window.addEventListener('weldguide:inputschange',()=>renderInputs());
  if(failed){$('wgp33RenderStatus').textContent='WebGL недоступен в этом WebView — основное приложение остаётся доступным.';$('wgp33RenderStatus').classList.add('wgp33-error');canvas.style.display='none';}
  else{try{init();$('wgp33RenderStatus').textContent='WebGL активен · локальная 3D-сцена';$('wgp33RenderStatus').classList.add('wgp33-good');loop(0);}catch(err){failed=true;$('wgp33RenderStatus').textContent='WebGL не запущен: '+String(err.message||err);$('wgp33RenderStatus').classList.add('wgp33-error');}}
  updateTelemetry();

  // Stop the expensive WebGL draw loop while the 3D panel is off-screen or its page is hidden.
  // IntersectionObserver resumes it automatically when the user returns to the scene.
  if(typeof IntersectionObserver==='function'){
    const sceneObserver=new IntersectionObserver(entries=>{
      sceneVisible=entries.some(entry=>entry.target===host&&entry.isIntersecting&&entry.intersectionRatio>0.01);
      if(!sceneVisible&&frameId){cancelAnimationFrame(frameId);frameId=0;}
      else if(sceneVisible&&!document.hidden&&!failed&&gl&&!frameId){frameId=requestAnimationFrame(loop);}
    },{threshold:0.01});
    sceneObserver.observe(host);
  }
  // Android WebView may drop WebGL resources when memory is reclaimed. Rebuild GPU resources on restore.
  if(canvas&&gl){
    canvas.addEventListener('webglcontextlost',event=>{
      event.preventDefault();
      failed=true;
      if(frameId)cancelAnimationFrame(frameId);
      frameId=0;
      activePointers.clear();
      pinchDistance=0;
      dragging=false;
      $('wgp33RenderStatus').textContent='WebGL временно приостановлен · восстановление…';
      $('wgp33RenderStatus').classList.remove('wgp33-good');
      $('wgp33RenderStatus').classList.add('wgp33-error');
    },false);
    canvas.addEventListener('webglcontextrestored',()=>{
      try{
        buffers=[];
        meshes={};
        program=null;
        init();
        failed=false;
        lastFrameTime=0;
        lastUi=0;
        $('wgp33RenderStatus').textContent='WebGL восстановлен · локальная 3D-сцена';
        $('wgp33RenderStatus').classList.remove('wgp33-error');
        $('wgp33RenderStatus').classList.add('wgp33-good');
        if(sceneVisible&&!document.hidden&&!frameId)frameId=requestAnimationFrame(loop);
      }catch(err){
        failed=true;
        $('wgp33RenderStatus').textContent='Не удалось восстановить WebGL: '+String(err.message||err);
        $('wgp33RenderStatus').classList.remove('wgp33-good');
        $('wgp33RenderStatus').classList.add('wgp33-error');
      }
    },false);
  }
  document.addEventListener('visibilitychange',()=>{
    if(document.hidden){
      if(frameId)cancelAnimationFrame(frameId);
      frameId=0;
      activePointers.clear();
      pinchDistance=0;
      dragging=false;
      if(deadmanInput){deadmanInput=null;setDeadmanHeld(false,false);}
    }else if(!failed&&gl&&sceneVisible&&!frameId){
      frameId=requestAnimationFrame(loop);
    }
  });
  window.addEventListener('resize',resize);
  window.addEventListener('beforeunload',()=>{if(frameId)cancelAnimationFrame(frameId);for(const b of buffers)gl.deleteBuffer(b);});
})();
