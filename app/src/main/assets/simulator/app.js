(() => {
  "use strict";
  const $ = (id) => document.getElementById(id);
  const ROBOT_PROFILE = window.WeldGuideRobotProfiles && window.WeldGuideRobotProfiles.classicKR16;
  if (!ROBOT_PROFILE) throw new Error("Не загружен общий профиль робота simulator/robot-profiles.js");
  const KINEMATICS = window.WeldGuideKinematics;
  if (!KINEMATICS) throw new Error("Не загружен модуль кинематики simulator/robot-kinematics.js");
  const DEFAULT_PROGRAM = [
    "DEF TRAINER_TEST()",
    "  BAS(#INITMOV, 0)",
    "  $OUT[1] = TRUE",
    "  WAIT SEC 1",
    "  $OUT[1] = FALSE",
    "  PTP P1",
    "END"
  ];
  const PROGRAM_PRESETS = {
    default: [...DEFAULT_PROGRAM],
    pulse: [
      "DEF PULSE_OUTPUT()",
      "  BAS(#INITMOV, 0)",
      "  $OUT[1] = TRUE",
      "  WAIT SEC 0.5",
      "  $OUT[1] = FALSE",
      "END"
    ],
    sequence: [
      "DEF OUTPUT_SEQUENCE()",
      "  BAS(#INITMOV, 0)",
      "  $OUT[1] = TRUE",
      "  WAIT SEC 0.5",
      "  $OUT[1] = FALSE",
      "  $OUT[2] = TRUE",
      "  WAIT SEC 0.5",
      "  $OUT[2] = FALSE",
      "  $OUT[3] = TRUE",
      "  WAIT SEC 0.5",
      "  $OUT[3] = FALSE",
      "END"
    ],
    ptp: [
      "DEF PTP_DEMO()",
      "  BAS(#INITMOV, 0)",
      "  PTP HOME",
      "  WAIT SEC 0.5",
      "  PTP P1",
      "  WAIT SEC 0.5",
      "  PTP HOME",
      "END"
    ],
    positioning: [
      "DEF POSITIONING_DEMO()",
      "  BAS(#INITMOV, 0)",
      "  PTP HOME",
      "  WAIT SEC 0.5",
      "  PTP P1",
      "  WAIT SEC 0.5",
      "  PTP P2",
      "  WAIT SEC 0.5",
      "  PTP HOME",
      "END"
    ],
    "cell-cycle": [
      "DEF CELL_CYCLE()",
      "  BAS(#INITMOV, 0)",
      "  $OUT[1] = FALSE",
      "  $OUT[2] = FALSE",
      "  PTP HOME",
      "  $OUT[1] = TRUE",
      "  WAIT SEC 0.5",
      "  PTP P1",
      "  $OUT[2] = TRUE",
      "  WAIT SEC 0.5",
      "  PTP P2",
      "  $OUT[2] = FALSE",
      "  PTP HOME",
      "  $OUT[1] = FALSE",
      "END"
    ],
    "signal-seq": [
      "DEF SIGNAL_SEQUENCE()",
      "  BAS(#INITMOV, 0)",
      "  $OUT[1] = TRUE",
      "  $OUT[2] = TRUE",
      "  WAIT SEC 1",
      "  $OUT[1] = FALSE",
      "  $OUT[2] = FALSE",
      "END"
    ],
    "io-check": [
      "DEF IO_CHECK()",
      "  BAS(#INITMOV, 0)",
      "  $OUT[1] = TRUE",
      "  WAIT SEC 0.5",
      "  $OUT[1] = FALSE",
      "  $OUT[2] = TRUE",
      "  WAIT SEC 0.5",
      "  $OUT[2] = FALSE",
      "  $OUT[3] = TRUE",
      "  WAIT SEC 0.5",
      "  $OUT[3] = FALSE",
      "END"
    ],
    fixture: [
      "DEF FIXTURE_SEQUENCE()",
      "  BAS(#INITMOV, 0)",
      "  $OUT[1] = TRUE",
      "  WAIT SEC 0.5",
      "  $OUT[2] = TRUE",
      "  WAIT SEC 1",
      "  $OUT[2] = FALSE",
      "  $OUT[1] = FALSE",
      "END"
    ],
    "cell-ready": [
      "DEF CELL_READY()","  BAS(#INITMOV, 0)","  $OUT[1] = FALSE","  $OUT[2] = FALSE","  $OUT[3] = FALSE","  WAIT SEC 0.5","  $OUT[3] = TRUE","  WAIT SEC 0.5","  $OUT[3] = FALSE","END"
    ],
    "arc-cycle": ["DEF TRAINING_ARC_CYCLE()","  BAS(#INITMOV, 0)","  $OUT[1] = FALSE","  PTP HOME","  PTP P1","  $OUT[3] = TRUE","  WAIT SEC 1","  PTP P2","  WAIT SEC 1","  $OUT[3] = FALSE","  PTP HOME","END"],
    "seam-start": ["DEF SEAM_START_DEMO()","  BAS(#INITMOV, 0)","  $OUT[1] = TRUE","  WAIT SEC 0.5","  $OUT[2] = TRUE","  WAIT SEC 0.5","  $OUT[3] = TRUE","  WAIT SEC 1","  $OUT[3] = FALSE","  $OUT[2] = FALSE","  $OUT[1] = FALSE","END"],
    "weave-demo": ["DEF WEAVE_DEMO()","  BAS(#INITMOV, 0)","  PTP HOME","  PTP P1","  WAIT SEC 0.3","  PTP P2","  WAIT SEC 0.3","  PTP P1","  WAIT SEC 0.3","  PTP P2","  PTP HOME","END"],
    "fault-recovery": ["DEF FAULT_RECOVERY_TRAINING()","  BAS(#INITMOV, 0)","  $OUT[1] = FALSE","  $OUT[2] = FALSE","  $OUT[3] = FALSE","  WAIT SEC 0.5","  PTP HOME","  $OUT[3] = TRUE","END"],
    "home-check": ["DEF HOME_CHECK()","  BAS(#INITMOV, 0)","  PTP P1","  WAIT SEC 0.5","  PTP P2","  WAIT SEC 0.5","  PTP HOME","  $OUT[1] = FALSE","  $OUT[2] = FALSE","END"],
    "wait-input": ["DEF WAIT_INPUT_SCHEME()","  BAS(#INITMOV, 0)","  $OUT[1] = TRUE","  WAIT FOR $IN[1] == TRUE","  $OUT[1] = FALSE","  $OUT[2] = TRUE","  WAIT SEC 0.5","  $OUT[2] = FALSE","END"]
  };
  const PROGRAM_META = {
    default:{name:"TRAINER_TEST.SRC",description:"Включает выход, выдерживает паузу, выключает выход и выполняет условное перемещение."},
    pulse:{name:"PULSE_OUTPUT.SRC",description:"Короткий импульс на $OUT[1]. Пример логики для лампы или учебного сигнала."},
    sequence:{name:"OUTPUT_SEQUENCE.SRC",description:"Последовательно включает и выключает $OUT[1], $OUT[2] и $OUT[3] с паузой между сигналами."},
    ptp:{name:"PTP_DEMO.SRC",description:"Учебное движение HOME → P1 → HOME. Интерполяция меняет шесть виртуальных осей; это не рассчитанная траектория робота KUKA."},
    positioning:{name:"POSITIONING_DEMO.SRC",description:"Маршрут HOME → P1 → P2 → HOME. При каждой команде PTP виртуальный манипулятор анимированно меняет позу; все точки условные."},
    "cell-cycle":{name:"CELL_CYCLE.SRC",description:"Учебный цикл: сбросить сигналы, перейти в HOME, включить условный зажим OUT 1, пройти P1 и P2, затем вернуться в HOME и выключить выходы. Без датчиков и реального оборудования."},
    "signal-seq":{name:"SIGNAL_SEQUENCE.SRC",description:"Одновременно устанавливает два виртуальных выхода, выдерживает паузу и выключает их. Физическое оборудование не подключено."},
    "io-check":{name:"IO_CHECK.SRC",description:"Последовательно проверяет три виртуальных выхода $OUT[1]–$OUT[3] с короткими паузами."},
    fixture:{name:"FIXTURE_SEQUENCE.SRC",description:"Учебный сценарий: включить условный зажим OUT 1, затем индикатор цикла OUT 2, выдержать паузу и выключить сигналы. Не подключать к реальной ячейке без проверки I/O-карты."},
    "cell-ready":{name:"CELL_READY.SRC",description:"Учебная подготовка: сбросить три виртуальных сигнала, выдержать паузу и кратко включить сигнал готовности OUT 3."},
    "arc-cycle":{name:"TRAINING_ARC_CYCLE.SRC",description:"Учебная подготовка, условный сигнал процесса, переходы PTP и возврат HOME. Все выходы виртуальные."},
    "seam-start":{name:"SEAM_START_DEMO.SRC",description:"Последовательность подготовки процесса: три виртуальных сигнала, выдержка и сброс."},
    "weave-demo":{name:"WEAVE_DEMO.SRC",description:"Повторные переходы PTP между условными P1 и P2. Реальное колебание TCP не моделируется."},
    "fault-recovery":{name:"FAULT_RECOVERY_TRAINING.SRC",description:"Сброс виртуальных выходов, возврат HOME и сигнал готовности. Не сбрасывает реальные ошибки."},
    "home-check":{name:"HOME_CHECK.SRC",description:"Переходы через условные P1/P2, возврат в HOME и сброс выходов."},
    "wait-input":{name:"WAIT_INPUT_SCHEME.SRC",description:"Реальное для учебного интерпретатора условие WAIT FOR $IN[1] == TRUE: программа ждёт переключения виртуального входа IN 1, затем сбрасывает выход и продолжает цикл."},
  };
  const state = {
    mode:"T1", ov:10, estop:false, drives:false, running:false, paused:false,
    activeAxis:null, deadman:false, frame:"JOINT", view:"program", coordMode:"axis",
    currentLine:0, messages:[], outputs:{1:false,2:false,3:false}, inputs:Object.fromEntries(Array.from({length:16},(_,i)=>[i+1,false])),
    axes:[...ROBOT_PROFILE.homeAxes], cart:[...ROBOT_PROFILE.waypoints.HOME.cart],
    programLines:[...DEFAULT_PROGRAM], keyboardShift:false,
    motionTimer:null, runTimer:null, runCancel:null, runToken:0,
    camera:{yaw:-Math.PI/4,zoom:1}
  };
  // Shared source of truth: classic KR 16 / KR C2 reference profile.
  const limits = ROBOT_PROFILE.axisRanges;
  const clamp = (n,min,max)=>Math.max(min,Math.min(max,n));
  function persistAxes(){try{localStorage.setItem("wg_axis_values",JSON.stringify(state.axes));}catch(_){}}
  function persistCart(){try{localStorage.setItem("wg_cart_values",JSON.stringify(state.cart));}catch(_){}}
  function persistCamera(){try{localStorage.setItem("wg_camera_view",JSON.stringify(state.camera));}catch(_){}}
  try{const savedCamera=JSON.parse(localStorage.getItem("wg_camera_view")||"null");if(savedCamera&&Number.isFinite(savedCamera.yaw)&&Number.isFinite(savedCamera.zoom)){state.camera.yaw=savedCamera.yaw;state.camera.zoom=clamp(savedCamera.zoom,.72,1.22);}}catch(_){}
  const escapeHtml = (s)=>String(s).replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));

  function footer(text){ $("footerMessage").textContent=text; }
  function addMessage(code,text,type="info"){
    state.messages.unshift({code:String(code),text:String(text),type,time:new Date().toLocaleTimeString([], {hour:"2-digit",minute:"2-digit",second:"2-digit"})});
    state.messages=state.messages.slice(0,8);
    renderMessages();
    $("messageCount").textContent=state.messages.length;
    footer(text);
  }
  function blockMovement(message){
    addMessage("1376",message,"error");
    state.activeAxis=null;
    render();
  }
  function renderMessages(){
    const list=$("messageList");
    if(!state.messages.length){list.innerHTML='<div class="message info">Нет активных сообщений</div>';return;}
    list.innerHTML=state.messages.map(m=>'<div class="message '+m.type+'"><b>'+escapeHtml(m.code)+': '+escapeHtml(m.text)+'</b><small>'+escapeHtml(m.time)+'</small></div>').join("");
  }
  function updateCursorStatus(){
    const strip=$("programCursorStatus");
    if(!strip)return;
    if(!$("editorArea").classList.contains("hidden")){
      const editor=$("programEditor");
      const before=editor.value.slice(0,editor.selectionStart);
      const lineNo=before.split("\n").length;
      const column=before.length-before.lastIndexOf("\n");
      const lineCount=Math.max(1,editor.value.split("\n").length);
      const selected=editor.selectionStart!==editor.selectionEnd?" · RANGE":"";
      strip.textContent="EDIT · ZEILE "+String(lineNo).padStart(2,"0")+"/"+String(lineCount).padStart(2,"0")+" · SPALTE "+String(column).padStart(2,"0")+selected;
    }else{
      const total=Math.max(1,state.programLines.length);
      const line=clamp(state.currentLine,0,total-1)+1;
      strip.textContent=(state.running?"RUN":"PROGRAM")+" · ZEILE "+String(line).padStart(2,"0")+"/"+String(total).padStart(2,"0")+" · "+(state.running?"ACTIVE":"READY");
    }
  }
  function renderProgram(){
    const pre=$("programCode");
    pre.innerHTML=state.programLines.map((line,i)=>{
      const safe=escapeHtml(line)
        .replace(/\b(DEF|END|BAS|WAIT|SEC|PTP|LIN|CIRC|IF|THEN|ELSE|ENDIF|FOR|ENDFOR)\b/gi,"<em>$1</em>")
        .replace(/(\$OUT\[\d+\])/gi,"<em>$1</em>")
        .replace(/\b(TRUE|FALSE)\b/gi,"<strong>$1</strong>");
      return '<span class="line'+(i===state.currentLine?' current':'')+'"><i>'+(i===state.currentLine?'▶':'')+'</i><b>'+(i+1)+'</b> '+safe+'</span>';
    }).join("");
    if($("editorArea").classList.contains("hidden")) $("programEditor").value=state.programLines.join("\n");
    updateCursorStatus();
  }
  function loadSelectedExample(){
    const key=$("exampleSelect").value;
    const selected=PROGRAM_PRESETS[key];
    if(!selected)return;
    stopProgram("Загружен новый учебный пример.");
    state.programLines=[...selected];state.currentLine=0;state.outputs={1:false,2:false,3:false};
    const meta=PROGRAM_META[key];
    $("programFilename").textContent=meta.name;
    $("programCode").setAttribute("aria-label","KRL program "+meta.name);
    $("exampleDescription").textContent=meta.description;
    try{localStorage.setItem("wg_krl_program",state.programLines.join("\n"));}catch(_){}
    renderProgram();renderOutputs();setView("program");
    addMessage("0000","Загружен пример: "+meta.name+". Проверьте режим, виртуальные приводы и код перед запуском.","info");
  }
  function renderOutputs(){
    const labels={1:"Зажим · условно",2:"Индикатор цикла · условно",3:"Процесс / готовность · условно"};
    const outputs=Object.entries(state.outputs).sort((a,b)=>Number(a[0])-Number(b[0])).map(([n,on])=>'<div class="io-row"><span><i class="io-light '+(on?'on':'')+'"></i><span class="io-label">$OUT['+n+'] <small>'+escapeHtml(labels[n]||"Виртуальный сигнал")+'</small></span></span><b>'+(on?'TRUE':'FALSE')+'</b></div>').join("");
    const inputs=Object.entries(state.inputs||{}).sort((a,b)=>Number(a[0])-Number(b[0])).map(([n,on])=>'<button type="button" class="io-input-row" data-hmi-input="'+n+'" aria-pressed="'+(on?'true':'false')+'"><span><i class="io-light '+(on?'on':'')+'"></i><b>$IN['+n+']</b></span><b class="io-input-value">'+(on?'TRUE':'FALSE')+'</b></button>').join("");
    $("ioList").innerHTML='<div class="io-group-label">DIGITALE AUSGÄNGE · OUT</div>'+outputs+'<div class="io-group-label io-input-heading">DIGITALE EINGÄNGE · IN <small>Нажми вход, чтобы изменить его учебное состояние</small></div>'+inputs;
  }
  // Offline pseudo-3D digital twin: educational geometry only, not robot kinematics.
  function renderRobot(){
    const canvas = $("robotCanvas");
    if(!canvas) return;
    const ctx = canvas.getContext("2d");
    if(!ctx) return;
    const w=canvas.width,h=canvas.height;
    ctx.clearRect(0,0,w,h);
    const bg=ctx.createLinearGradient(0,0,w,h);
    bg.addColorStop(0,"#17232f"); bg.addColorStop(1,"#0b1118");
    ctx.fillStyle=bg; ctx.fillRect(0,0,w,h);
    const rad=d=>d*Math.PI/180;
    const project=p=>{
      const yaw=state.camera.yaw,zoom=state.camera.zoom;
      const rx=p.x*Math.cos(yaw)-p.y*Math.sin(yaw);
      const ry=p.x*Math.sin(yaw)+p.y*Math.cos(yaw);
      return {x:w*.5+rx*.72*zoom,y:h*.76-p.z*.72*zoom+ry*.18*zoom};
    };
    // Dark shop-floor grid in an isometric projection.
    ctx.save(); ctx.lineWidth=1; ctx.strokeStyle="#8ba3b31b";
    for(let v=-170;v<=170;v+=25){
      let a=project({x:v,y:-170,z:0}),b=project({x:v,y:170,z:0});
      ctx.beginPath();ctx.moveTo(a.x,a.y);ctx.lineTo(b.x,b.y);ctx.stroke();
      a=project({x:-170,y:v,z:0});b=project({x:170,y:v,z:0});
      ctx.beginPath();ctx.moveTo(a.x,a.y);ctx.lineTo(b.x,b.y);ctx.stroke();
    }
    ctx.restore();
    const baseShadow=project({x:0,y:0,z:0});
    ctx.save();ctx.fillStyle="#0008";ctx.beginPath();ctx.ellipse(baseShadow.x+4,baseShadow.y-1,44,12,0,0,Math.PI*2);ctx.fill();ctx.restore();
    // Use the same forward-kinematics chain as the WebGL robot and TCP telemetry.
    // The preview maps scene Y-up into its own vertical Z axis and scales millimetres to canvas units.
    const jointPose=KINEMATICS.forward(state.axes).jointPositionsScene;
    const previewPoint=(name)=>{
      const p=jointPose[name];
      return {x:p[0]*.07,y:p[2]*.07,z:p[1]*.07};
    };
    const p0=previewPoint("base");
    const shoulder=previewPoint("shoulder");
    const p2=shoulder;
    const p3=previewPoint("elbow");
    const p4=previewPoint("wrist4");
    const p5=previewPoint("wrist5");
    const p6=previewPoint("wrist6");
    const p7=previewPoint("tcp");
    const p1={x:p0.x,y:p0.y,z:p2.z*.55};
    // Pedestal, with layered bevels and highlights.
    function ellipse(x,y,rx,ry,fill,stroke){
      ctx.beginPath();ctx.ellipse(x,y,rx,ry,0,0,Math.PI*2);ctx.fillStyle=fill;ctx.fill();
      if(stroke){ctx.strokeStyle=stroke;ctx.lineWidth=1;ctx.stroke();}
    }
    const b1=project(p0),b2=project(p1);
    ctx.fillStyle="#4b5967";ctx.beginPath();ctx.moveTo(b1.x-24,b1.y-7);ctx.lineTo(b2.x-19,b2.y);ctx.lineTo(b2.x+19,b2.y);ctx.lineTo(b1.x+24,b1.y-7);ctx.closePath();ctx.fill();
    ellipse(b1.x,b1.y-7,24,8,"#687786","#263441");
    ellipse(b2.x,b2.y,19,7,"#778895","#2b3945");
    const pedestalGrad=ctx.createLinearGradient(b2.x-18,b2.y,b2.x+18,b2.y);
    pedestalGrad.addColorStop(0,"#3c4a57");pedestalGrad.addColorStop(.45,"#9aa8b0");pedestalGrad.addColorStop(1,"#35424e");
    ctx.fillStyle=pedestalGrad;ctx.fillRect(b2.x-18,b2.y-18,36,18);
    ellipse(b2.x,b2.y-18,18,6,"#b7c2c8","#3a4854");
    // Robot arm links: dark cast body, amber industrial shell, and a light edge.
    function link(pa,pb,width){
      const a=project(pa),b=project(pb);
      ctx.save();ctx.lineCap="round";ctx.lineJoin="round";ctx.shadowColor="#0009";ctx.shadowBlur=5;ctx.shadowOffsetY=3;
      ctx.strokeStyle="#18222b";ctx.lineWidth=width+8;ctx.beginPath();ctx.moveTo(a.x,a.y);ctx.lineTo(b.x,b.y);ctx.stroke();
      ctx.shadowColor="transparent";ctx.shadowBlur=0;ctx.shadowOffsetY=0;
      const g=ctx.createLinearGradient(a.x-8,a.y-8,b.x+8,b.y+8);
      g.addColorStop(0,"#ffd36c");g.addColorStop(.23,"#f7ad32");g.addColorStop(.58,"#d8871e");g.addColorStop(1,"#8d511a");
      ctx.strokeStyle=g;ctx.lineWidth=width;ctx.beginPath();ctx.moveTo(a.x,a.y);ctx.lineTo(b.x,b.y);ctx.stroke();
      ctx.strokeStyle="#fff0b7a8";ctx.lineWidth=Math.max(2,width*.13);ctx.beginPath();ctx.moveTo(a.x-2,a.y-2);ctx.lineTo(b.x-2,b.y-2);ctx.stroke();
      // dark seam rings make the links read as mechanical castings
      for(const t of [.13,.87]){const x=a.x+(b.x-a.x)*t,y=a.y+(b.y-a.y)*t;ctx.strokeStyle="#754719";ctx.lineWidth=2;ctx.beginPath();ctx.moveTo(x-3,y-3);ctx.lineTo(x+3,y+3);ctx.stroke();}
      ctx.restore();
    }
    function joint(p,r,label,dx=0,dy=-12){
      const q=project(p);ctx.save();ctx.shadowColor="#000c";ctx.shadowBlur=7;ctx.shadowOffsetY=2;
      const g=ctx.createRadialGradient(q.x-r*.35,q.y-r*.42,1,q.x,q.y,r*1.3);
      g.addColorStop(0,"#d7e0e5");g.addColorStop(.28,"#657582");g.addColorStop(.65,"#293641");g.addColorStop(1,"#111820");
      ctx.fillStyle=g;ctx.beginPath();ctx.arc(q.x,q.y,r,0,Math.PI*2);ctx.fill();ctx.shadowBlur=0;ctx.shadowOffsetY=0;
      ctx.strokeStyle="#c7d3dc";ctx.lineWidth=1.4;ctx.beginPath();ctx.arc(q.x,q.y,r*.78,-2.4,.65);ctx.stroke();
      ctx.strokeStyle="#f4ad36";ctx.lineWidth=2.2;ctx.beginPath();ctx.arc(q.x,q.y,r*.48,-.8,1.1);ctx.stroke();
      ctx.fillStyle="#e3eaf0";ctx.font="bold 10px system-ui, sans-serif";ctx.textAlign="center";ctx.fillText(label,q.x+dx,q.y+dy);
      ctx.restore();
    }
    // Pedestal, six joint centres, wrist and torch all use the shared FK result.
    link(p0,p1,27);
    link(p1,p2,24);
    link(p2,p3,22);
    link(p3,p4,18);
    link(p4,p5,13);
    link(p5,p6,9);
    // Render the welding torch along the exact p6→TCP vector instead of a fixed screen-space diagonal.
    const flange=project(p6),tip=project(p7);
    ctx.save();ctx.lineCap="round";ctx.shadowColor="#000a";ctx.shadowBlur=4;
    ctx.strokeStyle="#151d25";ctx.lineWidth=8;ctx.beginPath();ctx.moveTo(flange.x,flange.y);ctx.lineTo(tip.x,tip.y);ctx.stroke();
    ctx.shadowBlur=0;
    const torchMetal=ctx.createLinearGradient(flange.x-3,flange.y-3,tip.x+3,tip.y+3);
    torchMetal.addColorStop(0,"#dce3e8");torchMetal.addColorStop(.45,"#7d8b96");torchMetal.addColorStop(1,"#34414c");
    ctx.strokeStyle=torchMetal;ctx.lineWidth=5;ctx.beginPath();ctx.moveTo(flange.x,flange.y);ctx.lineTo(tip.x,tip.y);ctx.stroke();
    ctx.strokeStyle="#e4edf1";ctx.lineWidth=1.2;ctx.beginPath();ctx.moveTo(flange.x,flange.y-1);ctx.lineTo(tip.x,tip.y-1);ctx.stroke();
    ctx.fillStyle="#f4ad36";ctx.beginPath();ctx.arc(tip.x,tip.y,2.2,0,Math.PI*2);ctx.fill();
    // TCP crosshair is centred on the calculated torch tip.
    ctx.strokeStyle="#6ee7ba";ctx.lineWidth=1.2;ctx.beginPath();ctx.moveTo(tip.x-8,tip.y);ctx.lineTo(tip.x+8,tip.y);ctx.moveTo(tip.x,tip.y-8);ctx.lineTo(tip.x,tip.y+8);ctx.stroke();
    ctx.restore();
    // Routed cable follows the forearm segment without inventing another joint pose.
    const q3=project(p3),q4=project(p4);
    ctx.save();ctx.strokeStyle="#252b30";ctx.lineWidth=3;ctx.lineCap="round";ctx.beginPath();
    ctx.moveTo(q3.x-5,q3.y+5);ctx.quadraticCurveTo((q3.x+q4.x)/2-12,(q3.y+q4.y)/2+12,q4.x-4,q4.y+4);ctx.stroke();
    ctx.strokeStyle="#77838a";ctx.lineWidth=1;ctx.beginPath();ctx.moveTo(q3.x-6,q3.y+4);ctx.quadraticCurveTo((q3.x+q4.x)/2-13,(q3.y+q4.y)/2+11,q4.x-5,q4.y+3);ctx.stroke();ctx.restore();
    joint(p0,9,"A1",0,-15);joint(p2,14,"A2",-1,-19);joint(p3,12,"A3",0,-17);joint(p4,9,"A4",1,-13);joint(p5,7,"A5",9,-9);joint(p6,6,"A6",10,-7);
    // Small world axes and viewport labels.
    ctx.save();ctx.font="bold 9px system-ui, sans-serif";ctx.textAlign="left";ctx.fillStyle="#a9bac7";ctx.fillText("VIRTUAL CELL",12,19);
    ctx.font="8px system-ui, sans-serif";ctx.fillStyle="#738594";ctx.fillText("6 AXIS  ·  OFFLINE",12,31);
    const ax={x:26,y:h-23};ctx.lineWidth=2;ctx.strokeStyle="#e66a6a";ctx.beginPath();ctx.moveTo(ax.x,ax.y);ctx.lineTo(ax.x+20,ax.y);ctx.stroke();ctx.fillStyle="#e66a6a";ctx.fillText("X",ax.x+22,ax.y+3);
    ctx.strokeStyle="#69b9ff";ctx.beginPath();ctx.moveTo(ax.x,ax.y);ctx.lineTo(ax.x-11,ax.y-8);ctx.stroke();ctx.fillStyle="#69b9ff";ctx.fillText("Y",ax.x-20,ax.y-10);
    ctx.strokeStyle="#72d6a4";ctx.beginPath();ctx.moveTo(ax.x,ax.y);ctx.lineTo(ax.x,ax.y-20);ctx.stroke();ctx.fillStyle="#72d6a4";ctx.fillText("Z",ax.x+3,ax.y-20);
    ctx.fillStyle="#a3b3c0";ctx.textAlign="right";ctx.font="8px system-ui, sans-serif";ctx.fillText("POSE PREVIEW",w-10,19);
    ctx.restore();
    const readout=$("robotPose");
    if(readout)readout.textContent=state.axes.map((v,i)=>"A"+(i+1)+" "+v.toFixed(0)+"°").join(" · ");
  }

  function render(){
    $("modeStatus").textContent=state.mode;
    $("sideMode").textContent=state.mode;
    $("ovLabel").textContent=state.ov+"%";
    $("sideOv").textContent=state.ov+"%";
    $("sliderValue").textContent=state.ov+"%";
    $("ovSlider").value=state.ov;
    $("driveIndicator").textContent=state.drives?"I":"O";
    $("driveIndicator").classList.toggle("on",state.drives);
    $("driveIndicator").classList.toggle("off",!state.drives);
    $("sideDrives").textContent=state.drives?"Вкл.":"Выкл.";
    $("deadmanBtn").classList.toggle("held",state.deadman);
    $("deadmanBtn").setAttribute("aria-pressed",String(state.deadman));
    $("deadmanState").textContent=state.deadman?"РАЗРЕШЕНИЕ АКТИВНО · УДЕРЖИВАЙ":"РАЗРЕШЕНИЕ НЕ АКТИВНО";
    $("deadmanState").classList.toggle("active",state.deadman);
    $("runStatus").textContent=state.paused?"PAUSE":state.running?"RUN":"STOP";
    $("runStatus").classList.toggle("run",state.running&&!state.paused);
    $("runStatus").classList.toggle("stop",!state.running);
    $("runStatus").classList.toggle("paused",state.paused);
    const pauseBtn=$("pauseBtn");
    if(pauseBtn){pauseBtn.textContent=state.paused?"▶ RESUME":"Ⅱ PAUSE";pauseBtn.classList.toggle("active",state.paused);pauseBtn.setAttribute("aria-pressed",String(state.paused));}
    const jogLabels=state.frame==="JOINT"?["A1","A2","A3","A4","A5","A6"]:["X","Y","Z","A","B","C"];
    document.querySelectorAll("[data-axis-label]").forEach(el=>{
      const axis=Number(el.dataset.axisLabel);
      el.textContent=jogLabels[axis-1];
      el.classList.toggle("axis-active",state.activeAxis===axis);
    });
    $("jogTypeLabel").textContent=state.frame==="JOINT"?"JOINT":"CARTESIAN";
    $("sideAxis").textContent=state.activeAxis?jogLabels[state.activeAxis-1]:"—";
    $("sideAxis").style.color=state.activeAxis?"var(--orange)":"";
    $("stateText").textContent=state.estop?"Аварийный стоп активен":state.paused?"Программа приостановлена":state.running?"Выполняется тестовая программа":state.drives?"Виртуальные приводы включены":"Готов к обучению";
    $("stateDot").className="state-dot"+(state.estop?" error":state.running||state.drives?"":" warning");
    $("frameText").textContent="Система координат: "+state.frame;
    $("runText").textContent=state.paused?"Программа на паузе":state.running?"Программа выполняется":"Программа остановлена";
    state.axes.forEach((v,i)=>$("a"+(i+1)).textContent=v.toFixed(1)+"°");
    $("x").textContent=state.cart[0].toFixed(1)+" mm";
    $("y").textContent=state.cart[1].toFixed(1)+" mm";
    $("z").textContent=state.cart[2].toFixed(1)+" mm";
    $("ca").textContent=state.cart[3].toFixed(1)+"°";
    $("cb").textContent=state.cart[4].toFixed(1)+"°";
    $("cc").textContent=state.cart[5].toFixed(1)+"°";
    const clock=$("hmiClock");
    if(clock)clock.textContent=new Date().toLocaleTimeString([],{hour:"2-digit",minute:"2-digit"});
    $("modeSelect").value=state.mode;
    const estopButton=$("estopBtn");
    estopButton.classList.toggle("active",state.estop);
    estopButton.title=state.estop?"Сбросить виртуальный E-STOP; приводы останутся выключены":"Аварийный стоп: отключить виртуальные приводы и остановить программу";
    estopButton.setAttribute("aria-label",state.estop?"Сбросить виртуальный E-STOP":"Аварийный стоп");
    document.querySelectorAll(".frame").forEach(b=>b.classList.toggle("selected",b.dataset.frame===state.frame));
    document.querySelectorAll(".program-code .line").forEach((el,i)=>el.classList.toggle("current",i===state.currentLine));
    renderOutputs();
    renderRobot();
    updateCursorStatus();
  }
  function focusProgramLine(){
    const lines=$("programCode").querySelectorAll(".line");
    const target=lines[clamp(state.currentLine,0,Math.max(0,lines.length-1))];
    if(target)target.scrollIntoView({block:"nearest",inline:"nearest"});
    updateCursorStatus();
  }
  function moveEditorCaret(direction){
    const t=$("programEditor"),value=t.value,pos=t.selectionStart;
    let next=pos;
    if(direction==="left")next=Math.max(0,pos-1);
    else if(direction==="right")next=Math.min(value.length,pos+1);
    else{
      const lineStart=value.lastIndexOf("\n",pos-1)+1;
      const column=pos-lineStart;
      const lineIndex=value.slice(0,pos).split("\n").length-1;
      const starts=[0];
      for(let i=0;i<value.length;i++)if(value[i]==="\n")starts.push(i+1);
      const targetLine=clamp(lineIndex+(direction==="up"?-1:1),0,starts.length-1);
      const targetStart=starts[targetLine];
      const targetEnd=value.indexOf("\n",targetStart);
      const targetLength=(targetEnd<0?value.length:targetEnd)-targetStart;
      next=targetStart+Math.min(column,targetLength);
    }
    t.setSelectionRange(next,next);
    t.focus();
    updateCursorStatus();
  }
  function setView(view){
    state.view=view;
    document.querySelectorAll(".hmi-tab").forEach(b=>b.classList.toggle("active",b.dataset.view===view));
    document.querySelectorAll(".view").forEach(v=>v.classList.toggle("active",v.id==="view-"+view));
  }
  function setPage(page){
    document.querySelectorAll(".app-tab").forEach(b=>b.classList.toggle("active",b.dataset.page===page));
    document.querySelectorAll(".app-page").forEach(p=>p.classList.toggle("active",p.id==="page-"+page));
    try{localStorage.setItem("wg_active_page",page);}catch(_){}
    window.scrollTo({top:0,behavior:"smooth"});
  }

  let activeGuidedLesson = null;
  let activeGuideStep = 0;
  function setAppOrientation(orientation){
    const value=orientation==="portrait"?"portrait":"landscape";
    state.appOrientation=value;
    document.body.classList.toggle("app-orientation-landscape",value==="landscape");
    document.body.classList.toggle("app-orientation-portrait",value==="portrait");
    const button=$("orientationToggleBtn");
    const label=$("orientationToggleLabel");
    if(button){
      button.setAttribute("aria-pressed",String(value==="portrait"));
      button.setAttribute("title",value==="landscape"?"Переключить всё меню в вертикальный вид":"Переключить всё меню в горизонтальный вид");
      button.classList.toggle("active",value==="portrait");
    }
    if(label)label.textContent=value==="landscape"?"Горизонтально":"Вертикально";
    try{localStorage.setItem("wg_app_orientation",value);}catch(_){}
    try{
      if(window.WeldGuideAndroid&&typeof window.WeldGuideAndroid.setOrientation==="function"){
        window.WeldGuideAndroid.setOrientation(value);
      }
    }catch(_){}
    window.dispatchEvent(new CustomEvent("weldguide:orientationchange",{detail:{orientation:value}}));
  }
  const GUIDED_LESSONS={
    orientation:{title:"Ориентация пульта",steps:[
      {selector:"#orientationToggleBtn",title:"Шаг 1 · Переключи ориентацию",text:"Нажми переключатель в верхней панели. Вся компоновка — шапка, навигация, корпус KCP2, боковая панель и карточки — должна перестроиться. Это проверка адаптивного макета, а не физического поворота настоящего пульта.",done:()=>state.appOrientation!==activeGuidedLesson.startOrientation},
      {selector:".pendant",title:"Шаг 2 · Проверь видимость пульта",text:"Убедись, что корпус, экран KSS, softkeys, клавиатура и боковые органы управления остаются видимы. Пульт не должен исчезать после смены ориентации.",done:()=>!!document.querySelector(".pendant")&&getComputedStyle(document.querySelector(".pendant")).display!=="none"},
      {selector:"#orientationToggleBtn",title:"Шаг 3 · Верни исходную ориентацию",text:"Нажми переключатель ещё раз и верни ориентацию, с которой начался урок.",done:()=>state.appOrientation===activeGuidedLesson.startOrientation}
    ]},
    mode:{title:"Выбор режима",steps:[
      {selector:"#modeSelect",title:"Шаг 1 · Выбери T1",text:"Выбери T1 — режим учебного ручного знакомства. При смене режима разрешение движения должно сбрасываться.",done:()=>state.mode==="T1"},
      {selector:"#modeStatus",title:"Шаг 2 · Проверь строку состояния",text:"Найди T1 в статусной строке экрана KSS. Индикатор должен совпадать с выбранным режимом.",done:()=>state.mode==="T1"},
      {selector:"#modeSelect",title:"Шаг 3 · Сравни с AUT",text:"Выбери AUT. В автоматическом режиме ручной JOG недоступен; при смене режима тренажёр сбрасывает разрешение и выключает виртуальные приводы.",done:()=>state.mode==="AUT"&&!state.deadman&&!state.drives},
      {selector:"#modeSelect",title:"Шаг 4 · Вернись в T1",text:"Верни T1 для ручной учебной работы. Это сравнение режимов симулятора, не управление контроллером.",done:()=>state.mode==="T1"}
    ]},
    drives:{title:"Виртуальные приводы",steps:[
      {selector:"#modeSelect",title:"Шаг 1 · Установи T1",text:"Убедись, что выбран T1. В реальном KCP enabling switch — отдельный удерживаемый аппаратный элемент; здесь его логика только учебная.",done:()=>state.mode==="T1"},
      {selector:"#drivesOnBtn",title:"Шаг 2 · Включи виртуальные приводы",text:"Нажми I. Включение должно сработать только при снятом учебном E-STOP.",done:()=>state.drives&&!state.estop},
      {selector:"#driveIndicator",title:"Шаг 3 · Проверь индикатор",text:"Состояния индикатора HMI, панели управления и боковой карточки должны совпадать.",done:()=>state.drives&&!state.estop},
      {selector:"#drivesOffBtn",title:"Шаг 4 · Выключи приводы",text:"Нажми O. Индикатор должен показать OFF, разрешение JOG остаётся снятым.",done:()=>!state.drives&&!state.deadman}
    ]},
    position:{title:"Позиция и координаты",steps:[
      {selector:'.hmi-tab[data-view="position"]',title:"Шаг 1 · Открой Position",text:"Открой вкладку Position на экране KSS. В режиме AXIS появятся шесть виртуальных углов A1–A6 с ограничениями выбранного профиля.",done:()=>state.view==="position"},
      {selector:"#cartMode",title:"Шаг 2 · Покажи XYZABC",text:"Переключись в CARTESIAN. XYZ — положение TCP, ABC — его ориентация в учебной конвенции KUKA. Значения рассчитаны учебной кинематикой, а не взяты из заводских машинных данных.",done:()=>state.coordMode==="cart"},
      {selector:"#axisMode",title:"Шаг 3 · Верни осевой экран",text:"Верни AXIS и сравни углы с позой видимого манипулятора. Координаты и анимация используют общий FK-модуль.",done:()=>state.coordMode!=="cart"}
    ]},
    program:{title:"Загрузка и просмотр программы KRL",steps:[
      {selector:"#exampleSelect",title:"Шаг 1 · Выбери PTP-пример",text:"Выбери «04 · Перемещение PTP». Это учебный шаблон, а не программа, считанная с контроллера.",done:()=>$("exampleSelect").value==="ptp"},
      {selector:"#loadExampleBtn",title:"Шаг 2 · Загрузи пример",text:"Нажми «Загрузить». Найди DEF/END, PTP HOME, PTP P1 и WAIT SEC. Поддерживается только ограниченное учебное подмножество KRL.",done:()=>state.programLines.some(line=>/\bPTP\b/i.test(line))&&state.programLines.some(line=>/\bDEF\b/i.test(line))},
      {selector:"#programCode",title:"Шаг 3 · Разбери строки",text:"Найди начало программы, команду движения, паузу и END. Подсветка текущей строки помогает понять порядок исполнения, но не подтверждает промышленную траекторию.",done:()=>state.programLines.length>0},
      {selector:"#editProgramBtn",title:"Шаг 4 · Открой редактор",text:"Нажми «Изменить программу». В редакторе отображается текст, который можно изменить перед проверкой.",done:()=>!$("editorArea").classList.contains("hidden")},
      {selector:"#cancelEditBtn",title:"Шаг 5 · Закрой редактор",text:"Нажми «Отмена», чтобы вернуться к просмотру программы без применения изменений.",done:()=>$("editorArea").classList.contains("hidden")}
    ]},
    run:{title:"Запуск учебной программы",steps:[
      {selector:"#exampleSelect",title:"Шаг 1 · Выбери базовый пример",text:"Выбери «01 · Базовый цикл»: OUT 1 включается, выдерживает паузу и выключается.",done:()=>$("exampleSelect").value==="default"},
      {selector:"#loadExampleBtn",title:"Шаг 2 · Загрузи программу",text:"Загрузи шаблон и проверь, что код появился. Команды проходят проверку поддерживаемого подмножества KRL.",done:()=>state.programLines.length>0},
      {selector:"#modeSelect",title:"Шаг 3 · Перейди в AUT",text:"Выбери AUT. Симулятор должен снять ручное разрешение; JOG в этом режиме недоступен.",done:()=>state.mode==="AUT"&&!state.deadman},
      {selector:"#drivesOnBtn",title:"Шаг 4 · Включи виртуальные приводы",text:"Нажми I после проверки режима. Если E-STOP активен, включение должно быть заблокировано.",done:()=>state.drives&&!state.estop},
      {selector:"#startBtn",title:"Шаг 5 · Запусти цикл",text:"Нажми START. Следи за текущей строкой, состоянием выполнения и виртуальным OUT 1.",done:()=>state.running||state.currentLine>0},
      {selector:'.hmi-tab[data-view="io"]',title:"Шаг 6 · Проверь выход",text:"Открой I/O после старта и посмотри состояние OUT 1. Реальные назначения сигналов задаются проектом конкретной ячейки.",done:()=>state.view==="io"}
    ]},
    diagnostics:{title:"Виртуальные I/O и сообщения",steps:[
      {selector:'.hmi-tab[data-view="io"]',title:"Шаг 1 · Открой монитор I/O",text:"Перейди в окно цифровых входов и выходов. $OUT и $IN отображаются только внутри учебного приложения.",done:()=>state.view==="io"},
      {selector:'#view-io [data-hmi-input="1"]',title:"Шаг 2 · Измени вход",text:"Нажми строку $IN[1]. Значение FALSE должно смениться на TRUE, а индикатор и текст — обновиться вместе.",done:()=>!!(state.inputs&&state.inputs[1]===true)},
      {selector:'.hmi-tab[data-view="messages"]',title:"Шаг 3 · Открой журнал",text:"Перейди в Meldungen и прочитай последнюю запись. Сообщения — учебная модель, а не полный каталог кодов KSS.",done:()=>state.view==="messages"}
    ]},
    welding:{title:"Логика учебного цикла сварки",steps:[
      {selector:"#exampleSelect",title:"Шаг 1 · Выбери цикл",text:"Выбери «11 · Учебный цикл сварки». Пример показывает точки и условный сигнал процесса, но не настоящую дугу или производственную траекторию.",done:()=>$("exampleSelect").value==="arc-cycle"},
      {selector:"#loadExampleBtn",title:"Шаг 2 · Загрузи программу",text:"Найди PTP HOME, PTP P1, PTP P2 и OUT 3. OUT 3 здесь — условный сигнал процесса, а не подтверждение сварочного тока.",done:()=>state.programLines.some(line=>/PTP P1/i.test(line))&&state.programLines.some(line=>/\$OUT\[3\]/i.test(line))},
      {selector:"#modeSelect",title:"Шаг 3 · Выбери AUT",text:"Выбери AUT перед учебным запуском. Переключение режима снимает ручное разрешение.",done:()=>state.mode==="AUT"},
      {selector:"#drivesOnBtn",title:"Шаг 4 · Подготовь виртуальную систему",text:"Включи учебные приводы при снятом E-STOP. Это проверка состояния UI, не подготовка реальной сварочной ячейки.",done:()=>state.drives&&!state.estop},
      {selector:"#startBtn",title:"Шаг 5 · Запусти последовательность",text:"Запусти цикл и наблюдай за положением манипулятора и текущей строкой. Геометрия и динамика остаются учебными.",done:()=>state.running||state.currentLine>0},
      {selector:'.hmi-tab[data-view="io"]',title:"Шаг 6 · Проверь сигнал",text:"Открой I/O и проверь состояние OUT 3. Импульс может завершиться быстро, но последнее значение останется отображено.",done:()=>state.view==="io"}
    ]},
    route:{title:"Маршрут HOME → P1 → P2",steps:[
      {selector:"#exampleSelect",title:"Шаг 1 · Выбери маршрут",text:"Выбери «09 · Маршрут HOME → P1 → P2». Это учебные точки общего профиля визуальной модели.",done:()=>$("exampleSelect").value==="positioning"},
      {selector:"#loadExampleBtn",title:"Шаг 2 · Загрузи маршрут",text:"Проверь PTP HOME, PTP P1, PTP P2 и возврат в HOME. Координаты не являются реальными заводскими позициями.",done:()=>state.programLines.some(line=>/PTP P2/i.test(line))&&state.programLines.some(line=>/PTP HOME/i.test(line))},
      {selector:"#programCode",title:"Шаг 3 · Сравни порядок точек",text:"Проследи порядок HOME → P1 → P2 → HOME. Реальная достижимость и безопасность пути требуют машинных данных, проверок конфигурации и коллизий.",done:()=>state.programLines.length>0},
      {selector:"#modeSelect",title:"Шаг 4 · Выбери AUT",text:"Выбери AUT для условного запуска программы. Ручной JOG в этом режиме недоступен.",done:()=>state.mode==="AUT"},
      {selector:"#drivesOnBtn",title:"Шаг 5 · Включи виртуальные приводы",text:"Включи приводы при снятом E-STOP. В этой симуляции включение не разрешает безопасное реальное движение.",done:()=>state.drives&&!state.estop},
      {selector:"#startBtn",title:"Шаг 6 · Наблюдай за манипулятором",text:"Запусти маршрут и сравни движение 3D/2D-превью с текущей строкой. Это визуальная учебная интерполяция.",done:()=>state.running||state.currentLine>0}
    ]},
    recovery:{title:"Диагностика и восстановление",steps:[
      {selector:'.hmi-tab[data-view="messages"]',title:"Шаг 1 · Открой журнал",text:"Начни с Meldungen: журнал помогает увидеть сообщения об изменении виртуального состояния.",done:()=>state.view==="messages"},
      {selector:"#estopBtn",title:"Шаг 2 · Активируй учебный E-STOP",text:"Нажми виртуальный E-STOP. Ожидается останов программы, сброс разрешения и выключение приводов. Это не аппаратная функция безопасности.",done:()=>state.estop===true&&!state.drives&&!state.deadman},
      {selector:"#drivesOnBtn",title:"Шаг 3 · Проверь блокировку",text:"Попробуй включить приводы при активном E-STOP. Симулятор должен отказать и оставить приводы выключенными.",done:()=>state.estop===true&&!state.drives},
      {selector:"#estopBtn",title:"Шаг 4 · Сними учебный E-STOP",text:"Нажми E-STOP ещё раз. Сброс не должен автоматически включать виртуальные приводы.",done:()=>state.estop===false&&!state.drives},
      {selector:"#drivesOnBtn",title:"Шаг 5 · Включи после сброса",text:"Теперь нажми I. Приводы должны включиться только после снятия E-STOP; разрешение движения удерживается отдельно.",done:()=>state.drives===true&&!state.estop},
      {selector:'.hmi-tab[data-view="messages"]',title:"Шаг 6 · Проверь итоговый журнал",text:"Вернись к Meldungen и сравни записи до и после сброса. Реальная процедура зависит от контроллера и проекта.",done:()=>state.view==="messages"}
    ]},
    "input-wait":{title:"Датчик и ожидание WAIT FOR",steps:[
      {selector:"#exampleSelect",title:"Шаг 1 · Выбери ожидание",text:"Выбери «16 · Схема ожидания входа». Программа ждёт, пока виртуальный $IN[1] станет TRUE.",done:()=>$("exampleSelect").value==="wait-input"},
      {selector:"#loadExampleBtn",title:"Шаг 2 · Загрузи KRL",text:"Нажми «Загрузить» и найди WAIT FOR $IN[1] == TRUE — это поддерживаемый учебный вариант команды.",done:()=>state.programLines.some(line=>/WAIT\s+FOR\s+\$IN\[1\]/i.test(line))},
      {selector:"#modeSelect",title:"Шаг 3 · Выбери AUT",text:"Переключи режим в AUT до запуска. При смене режима ручное разрешение снимается.",done:()=>state.mode==="AUT"},
      {selector:"#drivesOnBtn",title:"Шаг 4 · Включи виртуальные приводы",text:"Включи приводы при снятом E-STOP. Вход $IN[1] пока оставь в FALSE.",done:()=>state.drives&&!state.estop},
      {selector:"#startBtn",title:"Шаг 5 · Запусти ожидание",text:"Нажми START. Ожидается, что программа остановит продвижение на WAIT FOR, пока $IN[1] равен FALSE.",done:()=>state.running&&state.inputs&&state.inputs[1]===false},
      {selector:'.hmi-tab[data-view="io"]',title:"Шаг 6 · Открой I/O",text:"Открой монитор входов и выходов, не останавливая программу. Найди строку $IN[1].",done:()=>state.view==="io"},
      {selector:'#view-io [data-hmi-input="1"]',title:"Шаг 7 · Подай виртуальный сигнал",text:"Нажми $IN[1], чтобы установить TRUE. В учебном цикле это снимает ожидание; сигнал не подключён к настоящему датчику.",done:()=>!!(state.inputs&&state.inputs[1]===true)}
    ]}
  };
  function persistGuidedLesson(){try{if(activeGuidedLesson&&activeGuidedLesson.id!=="__cue"){localStorage.setItem("wg_guided_lesson",JSON.stringify({id:activeGuidedLesson.id,step:activeGuideStep,view:state.view,startOrientation:activeGuidedLesson.startOrientation||state.appOrientation}));}}catch(_){}}
  function ensureGuideDock(){
    let dock=$("lessonGuideDock");
    if(dock)return dock;
    dock=document.createElement("aside");
    dock.id="lessonGuideDock";
    dock.className="lesson-guide-dock";
    dock.setAttribute("role","dialog");
    dock.setAttribute("aria-live","polite");
    dock.setAttribute("aria-label","Подсказка интерактивного урока");
    dock.innerHTML='<div class="lesson-guide-copy"><span id="lessonGuideKicker">ИНТЕРАКТИВНЫЙ УРОК</span><h2 id="lessonGuideTitle"></h2><img id="lessonGuideArt" class="lesson-guide-art" alt="" width="380" height="150" hidden><p id="lessonGuideText"></p><div class="lesson-guide-progress" role="progressbar" aria-label="Шаги урока" aria-valuemin="0" aria-valuemax="100" aria-valuenow="0"><span id="lessonGuideProgress"></span></div><small id="lessonGuideStatus"></small></div><div class="lesson-guide-actions"><button type="button" id="lessonGuideBack">← Назад</button><button type="button" id="lessonGuideNext">Дальше →</button><button type="button" id="lessonGuideClose" aria-label="Закрыть подсказку">✕</button></div>';
    document.body.appendChild(dock);
    $("lessonGuideBack").addEventListener("click",()=>{if(activeGuideStep>0){activeGuideStep--;persistGuidedLesson();renderGuideStep();}});
    $("lessonGuideNext").addEventListener("click",()=>advanceGuidedLesson(true));
    $("lessonGuideClose").addEventListener("click",finishGuidedLesson);
    return dock;
  }
  function renderGuideStep(){
    if(!activeGuidedLesson)return;
    document.querySelectorAll(".wg-lesson-target").forEach(el=>el.classList.remove("wg-lesson-target"));
    const dock=ensureGuideDock();
    const steps=activeGuidedLesson.steps||[];
    const step=steps[activeGuideStep];
    if(!step){finishGuidedLesson();return;}
    $("lessonGuideKicker").textContent=activeGuidedLesson.id==="__cue"?"ПОДСКАЗКА ПО ПЕРЕХОДУ":"ИНТЕРАКТИВНЫЙ УРОК";
    $("lessonGuideTitle").textContent=step.title||activeGuidedLesson.title||"Следующий шаг";
    $("lessonGuideText").textContent=step.text||"Нажми подсвеченный элемент и следуй инструкции.";
    $("lessonGuideStatus").textContent="Шаг "+(activeGuideStep+1)+" из "+steps.length+" · "+(activeGuidedLesson.title||"Пульт KCP2");
    const lessonArt=$("lessonGuideArt");
    const hasLessonArt=activeGuidedLesson.id!=="__cue"&&!!document.querySelector('#page-guide [data-guided-lesson="'+activeGuidedLesson.id+'"]');
    lessonArt.hidden=!hasLessonArt;
    if(hasLessonArt){lessonArt.src="assets/lessons/"+activeGuidedLesson.id+".svg";lessonArt.alt="Схема урока: "+(activeGuidedLesson.title||"KCP2");}
    const progress=Math.round(((activeGuideStep+1)/steps.length)*100);
    $("lessonGuideProgress").style.width=progress+"%";
    $("lessonGuideProgress").parentElement.setAttribute("aria-valuenow",String(progress));
    $("lessonGuideBack").disabled=activeGuideStep===0;
    $("lessonGuideNext").textContent=activeGuideStep===steps.length-1?"Завершить ✓":"Дальше →";
    const target=step.selector?document.querySelector(step.selector):null;
    if(target){
      target.classList.add("wg-lesson-target");
      try{target.scrollIntoView({behavior:"smooth",block:"center",inline:"nearest"});}catch(_){}
    }else if(step.selector){
      $("lessonGuideStatus").textContent+=" · элемент не найден: "+step.selector;
    }
    dock.classList.add("visible");
  }
  function startGuidedLesson(id){
    const lesson=GUIDED_LESSONS[id];
    if(!lesson)return;
    activeGuidedLesson={id,title:lesson.title,steps:lesson.steps,startOrientation:state.appOrientation};
    activeGuideStep=0;
    // Lessons start from a known virtual state so the expected action is repeatable.
    if(["drives","run","welding","route","input-wait","recovery","mode"].includes(id)){
      if(state.running||state.paused)stopProgram("Начат новый учебный сценарий.");
      stopJog();state.deadman=false;state.estop=false;state.drives=false;state.paused=false;state.mode=(id==="mode"||id==="drives")?"AUT":"T1";
      state.outputs={1:false,2:false,3:false};
    }
    if(id==="input-wait"||id==="diagnostics"){state.inputs=state.inputs||{};state.inputs[1]=false;}
    if(id==="recovery")stopProgram("Начат учебный сценарий диагностики.");
    render();
    setPage("simulator");
    // Always begin at the program view; the learner must perform the indicated UI action.
    setView("program");
    persistGuidedLesson();
    renderGuideStep();
  }
  function showSpotlightCue(selector,title,message){
    activeGuidedLesson={id:"__cue",title,steps:[{selector,title,text:message,done:()=>true}]};
    activeGuideStep=0;
    renderGuideStep();
  }
  function finishGuidedLesson(){
    const wasLesson=activeGuidedLesson&&activeGuidedLesson.id!=="__cue";
    const title=activeGuidedLesson&&activeGuidedLesson.title;
    activeGuidedLesson=null;
    activeGuideStep=0;
    if(wasLesson){try{localStorage.removeItem("wg_guided_lesson");}catch(_){}}
    document.querySelectorAll(".wg-lesson-target").forEach(el=>el.classList.remove("wg-lesson-target"));
    const dock=$("lessonGuideDock");
    if(dock)dock.classList.remove("visible");
    if(wasLesson){footer("Урок завершён: "+title+". Можно открыть другую карточку в разделе «Руководство».");}
  }
  function advanceGuidedLesson(force){
    if(!activeGuidedLesson)return;
    const step=activeGuidedLesson.steps[activeGuideStep];
    if(!force&&step&&typeof step.done==="function"&&!step.done()){
      $("lessonGuideStatus").textContent="Сначала выполни действие на подсвеченном элементе.";
      return;
    }
    if(activeGuideStep>=activeGuidedLesson.steps.length-1){finishGuidedLesson();return;}
    activeGuideStep++;
    persistGuidedLesson();
    renderGuideStep();
  }
  function observeGuidedAction(event){
    if(!activeGuidedLesson||!event.target||event.target.closest("#lessonGuideDock"))return;
    const step=activeGuidedLesson.steps[activeGuideStep];
    if(!step||!step.selector)return;
    const target=document.querySelector(step.selector);
    const eventElement=event.target.closest?event.target.closest("button,select,input,textarea,[role='button'],.hmi-tab,.program-code"):event.target;
    const ioReplacementMatch=/^#view-io \[data-hmi-input="(\d+)"\]$/.exec(step.selector);
    const detachedIoClick=!!(ioReplacementMatch&&eventElement&&eventElement.dataset&&eventElement.dataset.hmiInput===ioReplacementMatch[1]);
    if(!target||!(target===event.target||target===eventElement||target.contains(event.target)||target.contains(eventElement)||detachedIoClick))return;
    window.setTimeout(()=>{
      if(!activeGuidedLesson||activeGuidedLesson.steps[activeGuideStep]!==step)return;
      if(typeof step.done!=="function"||step.done())advanceGuidedLesson(false);
      else $("lessonGuideStatus").textContent="Теперь нажми нужный пункт или выбери правильное значение.";
    },140);
  }

  function setMode(mode){
    const allowed=["T1","T2","AUT","AUT EXT"];
    if(!allowed.includes(mode)){addMessage("0004","Неизвестный режим контроллера: "+String(mode),"error");return;}
    if(state.mode===mode)return;
    const previous=state.mode;
    // Changing mode always releases manual motion and the enabling switch.
    stopJog();
    state.deadman=false;
    state.mode=mode;
    if(mode==="AUT"||mode==="AUT EXT"){
      state.drives=false;
      if(state.running||state.paused)stopProgram("Смена режима: выполнение учебной программы остановлено.");
    }
    addMessage("0000","Режим изменён: "+previous+" → "+mode+". Разрешение ручного движения снято.","info");
    render();
  }
  function stopJog(){
    if(state.motionTimer!==null){clearInterval(state.motionTimer);state.motionTimer=null;}
    document.querySelectorAll(".jog.pressed").forEach(b=>b.classList.remove("pressed"));
    document.querySelectorAll(".jog").forEach(b=>{b._jogActive=false;});
    state.activeAxis=null;
    render();
  }
  function startJog(axis,dir,button){
    if(state.estop){blockMovement("Движение заблокировано: активен E-STOP.");return;}
    if(state.mode!=="T1"&&state.mode!=="T2"){blockMovement("Ручное перемещение недоступно в режиме "+state.mode+".");return;}
    if(!state.deadman){blockMovement("JOG запрещён: удерживай виртуальную кнопку разрешения движения.");return;}
    if(!state.drives){blockMovement("Включи виртуальные приводы кнопкой I / RESET.");return;}
    stopJog();
    const jointMode=state.frame==="JOINT";
    state.activeAxis=axis;
    button.classList.add("pressed");button._jogActive=true;
    const tick=()=>{
      if(state.activeAxis!==axis||state.estop||!state.drives||!button._jogActive){stopJog();return;}
      const rate=(state.ov/100)*(jointMode||axis>=4?1.4:3.0);
      if(jointMode){
        const [min,max]=limits[axis-1];
        const next=clamp(state.axes[axis-1]+dir*rate,min,max);
        if(next===state.axes[axis-1]){
          stopJog();
          addMessage("0000","Достигнут учебный предел оси A"+axis+".","info");
          return;
        }
        state.axes[axis-1]=next;
      }else{
        const cartLimits=[[-2200,2200],[-2200,2200],[0,1800],[-360,360],[-180,180],[-360,360]];
        const targetPose=KINEMATICS.cartesianStep(state.cart,axis,dir*rate,state.frame);
        if(!targetPose||targetPose.some((value,i)=>value<cartLimits[i][0]||value>cartLimits[i][1])){
          stopJog();
          addMessage("0000","Достигнут учебный декартов предел или недопустима целевая поза TCP.","info");
          return;
        }
        const solved=KINEMATICS.inverse(targetPose,state.axes);
        if(!solved){
          stopJog();
          addMessage("1024","Не удалось достичь точки методом учебной IK. Попробуй другое направление или вернись к JOINT.","warning");
          return;
        }
        state.axes=solved;
      }
      state.cart=KINEMATICS.forward(state.axes).pose;
      persistAxes();persistCart();
      render();
    };
    tick();
    state.motionTimer=setInterval(tick,80);
    render();
  }
  function endJog(button){
    if(button)button._jogActive=false;
    if(state.motionTimer!==null){clearInterval(state.motionTimer);state.motionTimer=null;}
    document.querySelectorAll(".jog.pressed").forEach(b=>b.classList.remove("pressed"));
    document.querySelectorAll(".jog").forEach(b=>b._jogActive=false);
    state.activeAxis=null;
    persistAxes();
    render();
  }
  function stopProgram(message="Программа остановлена."){
    state.runToken++;
    state.running=false;
    state.paused=false;
    if(typeof state.runCancel==="function"){
      const cancelPendingDelay=state.runCancel;
      state.runCancel=null;
      cancelPendingDelay();
    }
    if(state.runTimer!==null){clearTimeout(state.runTimer);state.runTimer=null;}
    stopJog();
    render();
    footer(message);
  }
  function emergencyStop(){
    state.estop=!state.estop;
    // An E-STOP cycle always releases the enabling switch; resetting it never powers drives back on.
    state.deadman=false;
    state.deadmanPos=0;
    if(state.estop){
      state.drives=false;
      stopProgram("E-STOP: виртуальный останов активен.");
      addMessage("1025","E-STOP нажат в симуляторе. Разрешение движения снято, приводы отключены.","error");
    }else{
      state.drives=false;
      stopJog();
      addMessage("0000","E-STOP сброшен только в симуляторе. Приводы остаются выключенными; включи их отдельно после проверки состояния.","info");
    }
    render();
  }
  function resetDrives(){
    if(state.estop){addMessage("1025","Сначала сбрось виртуальный E-STOP.","error");return;}
    state.drives=true;
    addMessage("0000","Виртуальные приводы включены. Реальная готовность не проверяется.","info");
    render();
  }
  function delay(ms,token){
    return new Promise(resolve=>{
      let remaining=ms;
      let previous=performance.now();
      let timer=null;
      let settled=false;
      const finish=(ok)=>{
        if(settled)return;
        settled=true;
        if(timer!==null){
          clearTimeout(timer);
          if(state.runTimer===timer)state.runTimer=null;
          timer=null;
        }
        if(state.runCancel===cancel)state.runCancel=null;
        resolve(ok);
      };
      const cancel=()=>finish(false);
      const tick=()=>{
        const firedTimer=timer;
        timer=null;
        if(state.runTimer===firedTimer)state.runTimer=null;
        if(token!==state.runToken||state.estop){finish(false);return;}
        const now=performance.now();
        if(!state.paused)remaining-=now-previous;
        previous=now;
        if(remaining<=0){finish(true);return;}
        timer=setTimeout(tick,35);
        state.runTimer=timer;
      };
      if(token!==state.runToken||state.estop){finish(false);return;}
      state.runCancel=cancel;
      timer=setTimeout(tick,35);
      state.runTimer=timer;
    });
  }
  function togglePause(){
    if(!state.running){addMessage("0004","Пауза доступна только во время выполнения программы.","warning");return;}
    state.paused=!state.paused;
    addMessage("0000",state.paused?"Выполнение приостановлено. Нажми PAUSE / RESUME для продолжения.":"Выполнение продолжено.","info");
    render();
  }
  async function executeLine(index,token){
    if(token!==state.runToken||state.estop)return false;
    if(index<0||index>=state.programLines.length)return true;
    state.currentLine=index;
    const raw=state.programLines[index];
    const line=raw.replace(/;.*$/,"").trim();
    const output=line.match(/^\$OUT\[(\d+)\]\s*=\s*(TRUE|FALSE)\b/i);
    const waitFor=line.match(/^WAIT\s+FOR\s+\$IN\[(\d+)\]\s*==\s*(TRUE|FALSE)$/i);
    if(output){
      const n=Number(output[1]);
      if(n<1||n>64){addMessage("0004","$OUT допускает номера 1–64 в учебном режиме.","error");return false;}
      state.outputs[n]=output[2].toUpperCase()==="TRUE";
    }else if(waitFor){
      const inputNumber=Number(waitFor[1]), expected=waitFor[2].toUpperCase()==="TRUE";
      if(inputNumber<1||inputNumber>16){addMessage("0004","В учебном стенде доступны входы $IN[1]–$IN[16].","error");return false;}
      state.inputs=state.inputs||Object.fromEntries(Array.from({length:16},(_,i)=>[i+1,false]));
      setView("io");
      render();
      const sensorButton=document.querySelectorAll("#wgp33Inputs button")[inputNumber-1]||null;
      const hmiInput=document.querySelector('#view-io [data-hmi-input="'+inputNumber+'"]');
      const spotlightTargets=[sensorButton,hmiInput].filter(Boolean);
      spotlightTargets.forEach(target=>{
        target.style.outline="3px solid #ff9b28";
        target.style.outlineOffset="2px";
      });
      if(hmiInput)hmiInput.scrollIntoView({behavior:"smooth",block:"center"});
      else if(sensorButton)sensorButton.scrollIntoView({behavior:"smooth",block:"center"});
      const clearSensorSpotlight=()=>{
        spotlightTargets.forEach(target=>{target.style.outline="";target.style.outlineOffset="";});
      };
      footer("WAIT FOR · открой I/O и измени $IN["+inputNumber+"] на "+(expected?"TRUE":"FALSE"));
      addMessage("0000","Ожидание виртуального входа $IN["+inputNumber+"] = "+(expected?"TRUE":"FALSE")+". Измени подсвеченный вход на вкладке I/O.","warning");
      const waitStarted=performance.now();
      let waited=0,previous=waitStarted,matched=false;
      while(waited<15000){
        if(token!==state.runToken||state.estop){clearSensorSpotlight();return false;}
        const now=performance.now();
        if(!state.paused&&Boolean(state.inputs[inputNumber])===expected){
          matched=true;
          footer("Вход $IN["+inputNumber+"] получен · WAIT FOR завершён");
          addMessage("0000","Условие WAIT FOR выполнено: $IN["+inputNumber+"] = "+(expected?"TRUE":"FALSE")+".","info");
          break;
        }
        if(!state.paused)waited+=now-previous;
        previous=now;
        if(waited>=15000){
          clearSensorSpotlight();
          addMessage("1020","Тайм-аут учебного ожидания $IN["+inputNumber+"]. Переключи вход и запусти шаг снова.","error");
          footer("WAIT FOR прерван: 15 секунд без подходящего сигнала.");
          return false;
        }
        if(!(await delay(80,token))){clearSensorSpotlight();return false;}
      }
      clearSensorSpotlight();
      if(!matched)return false;
    }else if(/^WAIT\s+SEC\b/i.test(line)){
      const m=line.match(/^WAIT\s+SEC\s+([\d.]+)/i);
      if(!m||!Number.isFinite(Number(m[1]))){addMessage("0004","Проверь формат WAIT SEC: например WAIT SEC 1.","error");return false;}
      const seconds=clamp(Number(m[1]),0,5);
      render();return await delay(seconds*1000,token);
    }else if(/^PTP\s+(?:HOME|P1|P2)\b/i.test(line)){
      // Interpolate between illustrative waypoints; not real KUKA kinematics or a collision-checked path.
      const name=line.match(/^PTP\s+(HOME|P1|P2)\b/i)[1].toUpperCase();
      const waypoints=ROBOT_PROFILE.waypoints;
      const target=waypoints[name].axes;
      const startAxes=[...state.axes];
      const duration=clamp(70000/Math.max(1,state.ov),650,1800);
      const frames=24;
      for(let n=1;n<=frames;n++){
        if(token!==state.runToken||state.estop)return false;
        const t=n/frames,eased=t*t*(3-2*t);
        state.axes=target.map((v,i)=>startAxes[i]+(v-startAxes[i])*eased);
        state.cart=KINEMATICS.forward(state.axes).pose;
        persistAxes();persistCart();
        render();
        if(!(await delay(duration/frames,token)))return false;
      }
    }else if(line && !/^(DEF\b|END\b|BAS\s*\(|;|\$[A-Z0-9_]+\s*=)/i.test(line)){
      addMessage("0004","Строка "+(index+1)+" не поддерживается учебным интерпретатором: "+line,"error");
      return false;
    }
    render();
    return await delay(210,token);
  }
  async function runProgram(singleStep=false){
    const validationError=validateProgram(state.programLines);
    if(validationError){addMessage("0004","Запуск заблокирован: "+validationError,"error");return;}
    if(state.estop){blockMovement("Запуск заблокирован: активен E-STOP.");return;}
    if(state.mode!=="AUT"&&state.mode!=="AUT EXT"){blockMovement("Для запуска тестовой программы выбери AUT или AUT EXT.");return;}
    if(!state.drives){blockMovement("Запуск заблокирован: включи виртуальные приводы перед тестовым выполнением.");return;}
    if(state.running)return;
    if(state.currentLine>=state.programLines.length)state.currentLine=0;
    const token=++state.runToken;
    state.running=true;
    render();
    if(singleStep){
      const i=state.currentLine;
      const ok=await executeLine(i,token);
      if(token!==state.runToken)return;
      state.running=false;
      state.currentLine=Math.min(i+1,state.programLines.length);
      render();
      if(!ok)footer("Пошаговое выполнение остановлено.");
      else footer("Выполнен шаг "+(i+1)+".");
      return;
    }
    while(state.currentLine<state.programLines.length&&token===state.runToken&&!state.estop){
      const i=state.currentLine;
      const ok=await executeLine(i,token);
      if(!ok||token!==state.runToken||state.estop){
        if(token===state.runToken){state.running=false;render();}
        return;
      }
      state.currentLine=i+1;
      render();
    }
    if(token===state.runToken){
      state.running=false;
      state.currentLine=0;
      addMessage("0000","Учебная программа завершена.","info");
      render();
    }
  }
  function openProgramEditor(){
    const editor=$("programEditor");
    const source=state.programLines.join("\n");
    if(editor.value!==source)editor.value=source;
    $("editorArea").classList.remove("hidden");
    const lineIndex=clamp(state.currentLine,0,Math.max(0,state.programLines.length-1));
    const before=state.programLines.slice(0,lineIndex).join("\n");
    const lineStart=before.length+(lineIndex?1:0);
    const lineText=state.programLines[lineIndex]||"";
    const caret=lineStart+lineText.length;
    editor.focus();
    editor.setSelectionRange(caret,caret);
    updateCursorStatus();
    footer("Редактор KRL открыт · курсор на строке "+(lineIndex+1));
  }
  function validateProgram(lines){
    if(!Array.isArray(lines)||lines.length>300)return "В программе допускается не более 300 строк.";
    if(lines.some(s=>String(s).length>500))return "Одна строка не должна превышать 500 символов.";
    const meaningful=[];
    for(let i=0;i<lines.length;i++){
      const line=String(lines[i]).replace(/;.*$/,"").trim();
      if(line)meaningful.push({line,index:i});
    }
    if(!meaningful.length)return "Программа пустая.";
    const defs=meaningful.filter(x=>/^DEF\b/i.test(x.line));
    const ends=meaningful.filter(x=>/^END\b/i.test(x.line));
    if(defs.length!==1||ends.length!==1)return "Нужны ровно одна строка DEF и одна строка END.";
    if(!/^DEF\s+[A-Z_][A-Z0-9_]*\s*\([^)]*\)\s*$/i.test(meaningful[0].line))
      return "Строка 1 должна начинаться с DEF ИМЯ_ПРОГРАММЫ().";
    if(!/^END\s*$/i.test(meaningful[meaningful.length-1].line))
      return "END должен быть последней непустой строкой.";
    for(const item of meaningful){
      const line=item.line,i=item.index;
      if(/^DEF\b/i.test(line)||/^END\s*$/i.test(line))continue;
      if(/^BAS\s*\(\s*#INITMOV\s*,\s*0\s*\)\s*$/i.test(line))continue;
      if(/^PTP\s+(?:HOME|P1|P2)\s*$/i.test(line))continue;
      const out=line.match(/^\$OUT\[(\d+)\]\s*=\s*(TRUE|FALSE)$/i);
      if(out){
        const n=Number(out[1]);
        if(n<1||n>64)return "Строка "+(i+1)+": номер $OUT должен быть от 1 до 64.";
        continue;
      }
      if(/^WAIT\s+SEC\s+(?:\d+(?:\.\d*)?|\.\d+)$/i.test(line)){
        const seconds=Number(line.match(/[\d.]+$/)[0]);
        if(seconds>5)return "Строка "+(i+1)+": WAIT SEC ограничен 5 секундами в учебном режиме.";
        continue;
      }
      const waitFor=line.match(/^WAIT\s+FOR\s+\$IN\[(\d+)\]\s*==\s*(TRUE|FALSE)$/i);
      if(waitFor){
        const inputNumber=Number(waitFor[1]);
        if(inputNumber<1||inputNumber>16)return "Строка "+(i+1)+": в учебном стенде доступны только $IN[1]–$IN[16].";
        continue;
      }
      return "Строка "+(i+1)+" не поддерживается учебным интерпретатором. Доступны DEF/END, BAS(#INITMOV, 0), $OUT[n], WAIT SEC до 5 секунд, WAIT FOR $IN[n] == TRUE/FALSE и учебные PTP HOME/P1/P2.";
    }
    return "";
  }
  function applyProgram(){
    const lines=$("programEditor").value.replace(/\r/g,"").split("\n");
    const error=validateProgram(lines);
    if(error){addMessage("0004",error,"error");return;}
    state.programLines=lines.slice(0,300);
    state.currentLine=0;
    try{localStorage.setItem("wg_krl_program",state.programLines.join("\n"));}catch(_){}
    $("editorArea").classList.add("hidden");
    renderProgram();render();
    addMessage("0000","Учебная программа обновлена и сохранена на устройстве.","info");
  }
  function exportProgram(){
    const source=state.programLines.join("\n")+"\n";
    if(window.WeldGuideAndroid&&typeof window.WeldGuideAndroid.exportSource==="function"){
      window.WeldGuideAndroid.exportSource(source);
      footer("Открыто сохранение KRL-файла .SRC");
      return;
    }
    try{
      const url=URL.createObjectURL(new Blob([source],{type:"text/plain;charset=utf-8"}));
      const link=document.createElement("a");
      link.href=url;link.download="TRAINER_TEST.SRC";link.style.display="none";
      document.body.appendChild(link);link.click();link.remove();
      setTimeout(()=>URL.revokeObjectURL(url),1000);
      footer("Подготовлен файл TRAINER_TEST.SRC");
    }catch(_){addMessage("0002","Не удалось экспортировать файл в этом браузере.","error");}
  }
  function importProgramFile(file){
    if(!file)return;
    if(file.size>65536){addMessage("0004","Файл слишком большой: максимум 64 КБ.","error");return;}
    const reader=new FileReader();
    reader.onload=()=>{
      const raw=String(reader.result||"").replace(/^\uFEFF/,"");
      if(/[\x00-\x08\x0B\x0C\x0E-\x1F]/.test(raw)){
        addMessage("0004","Файл не похож на текстовый KRL .SRC.","error");return;
      }
      const lines=raw.replace(/\r/g,"").split("\n");
      const error=validateProgram(lines);
      if(error){addMessage("0004","Файл не загружен: "+error,"error");return;}
      $("programEditor").value=lines.slice(0,300).join("\n");
      $("editorArea").classList.remove("hidden");
      $("programEditor").focus();
      footer("Файл загружен в редактор. Проверьте код и нажмите «Применить код».");
      addMessage("0000","Файл "+file.name+" загружен в редактор; программа ещё не запущена.","info");
    };
    reader.onerror=()=>addMessage("0002","Не удалось прочитать файл.","error");
    reader.readAsText(file,"UTF-8");
  }
  // Top-level application navigation: guide, simulator and reference all work offline.
  document.querySelectorAll(".app-tab").forEach(b=>b.addEventListener("click",()=>setPage(b.dataset.page)));
  const orientationSaved=(()=>{try{return localStorage.getItem("wg_app_orientation");}catch(_){return null;}})();
  setAppOrientation(orientationSaved==="portrait"?"portrait":"landscape");
  $("orientationToggleBtn").addEventListener("click",()=>setAppOrientation(state.appOrientation==="landscape"?"portrait":"landscape"));
  document.querySelectorAll("[data-guided-lesson]").forEach(b=>b.addEventListener("click",()=>startGuidedLesson(b.dataset.guidedLesson)));

  // Search the offline lesson library without storing learning progress or sending data.
  const lessonSearch=$("lessonSearch");
  const lessonSearchCount=$("lessonSearchCount");
  const lessonSearchClear=$("lessonSearchClear");
  const lessonCards=[...document.querySelectorAll("#page-guide .lesson-card")];
  function filterLessonLibrary(){
    if(!lessonSearch)return;
    const query=lessonSearch.value.trim().toLocaleLowerCase("ru");
    let visible=0;
    lessonCards.forEach(card=>{
      const match=!query||card.textContent.toLocaleLowerCase("ru").includes(query)||!!card.querySelector("img")&&card.querySelector("img").alt.toLocaleLowerCase("ru").includes(query);
      card.hidden=!match;
      if(match)visible++;
    });
    if(lessonSearchCount)lessonSearchCount.textContent=visible+" из "+lessonCards.length+" уроков";
    if(lessonSearchClear)lessonSearchClear.disabled=!query;
  }
  if(lessonSearch){
    lessonSearch.addEventListener("input",filterLessonLibrary);
    lessonSearch.addEventListener("keydown",event=>{
      if(event.key==="Enter"){
        const first=lessonCards.find(card=>!card.hidden);
        const button=first&&first.querySelector("[data-guided-lesson]");
        if(button)button.click();
      }
    });
  }
  if(lessonSearchClear)lessonSearchClear.addEventListener("click",()=>{
    lessonSearch.value="";
    filterLessonLibrary();
    lessonSearch.focus();
  });
  filterLessonLibrary();

  document.addEventListener("click",observeGuidedAction);
  document.addEventListener("change",observeGuidedAction);
  document.addEventListener("keydown",e=>{if(e.key==="Escape"&&activeGuidedLesson)finishGuidedLesson();});

  document.querySelectorAll("[data-goto]").forEach(b=>b.addEventListener("click",()=>{
    setPage(b.dataset.goto);
    if(b.dataset.subview)setView(b.dataset.subview);
    else setView("program");
  }));
  document.querySelectorAll(".hmi-tab").forEach(b=>b.addEventListener("click",()=>setView(b.dataset.view)));
  document.querySelectorAll("[data-soft]").forEach(b=>b.addEventListener("click",()=>{
    if(b.classList.contains("esc-key")){
      if(!$("editorArea").classList.contains("hidden"))$("cancelEditBtn").click();
      else setView("messages");
      footer("ESC · возврат из текущего действия");
      return;
    }
    setView(b.dataset.soft);
    footer("Выбрано окно: "+b.textContent);
  }));
  $("axisMode").addEventListener("click",()=>{state.coordMode="axis";$("axisMode").classList.add("selected");$("cartMode").classList.remove("selected");$("axisCoords").classList.remove("hidden");$("cartCoords").classList.add("hidden");});
  $("cartMode").addEventListener("click",()=>{state.coordMode="cart";$("cartMode").classList.add("selected");$("axisMode").classList.remove("selected");$("cartCoords").classList.remove("hidden");$("axisCoords").classList.add("hidden");});
  $("modeSelect").addEventListener("change",e=>setMode(e.target.value));
    document.querySelectorAll("[data-mode-key]").forEach(button=>button.addEventListener("click",()=>{setMode(button.dataset.modeKey);$("modeSelect").value=button.dataset.modeKey;}));
  $("modeKnob").addEventListener("click",()=>{const modes=["T1","T2","AUT","AUT EXT"];setMode(modes[(modes.indexOf(state.mode)+1)%modes.length]);});
  const deadman=$("deadmanBtn");
  const releaseDeadman=()=>{if(!state.deadman)return;state.deadman=false;stopJog();render();};
  deadman.addEventListener("pointerdown",e=>{e.preventDefault();state.deadman=true;try{deadman.setPointerCapture(e.pointerId);}catch(_){}render();});
  deadman.addEventListener("pointerup",releaseDeadman);
  deadman.addEventListener("pointercancel",releaseDeadman);
  deadman.addEventListener("lostpointercapture",releaseDeadman);
  window.addEventListener("blur",releaseDeadman);
  // Leaving the app must not leave any simulated robot action running in the background.
  const stopForBackground=()=>{
    state.deadman=false;
    if(state.running||state.paused)stopProgram("Симуляция остановлена при переходе приложения в фон.");
    else stopJog();
    render();
  };
  document.addEventListener("visibilitychange",()=>{if(document.hidden)stopForBackground();});
  window.addEventListener("pagehide",stopForBackground);
  $("ovSlider").addEventListener("input",e=>{state.ov=Number(e.target.value);render();});
  document.querySelectorAll(".frame").forEach(b=>b.addEventListener("click",()=>{state.frame=b.dataset.frame;render();}));
  $("drivesOnBtn").addEventListener("click",resetDrives);
  $("drivesOffBtn").addEventListener("click",()=>{state.drives=false;stopJog();addMessage("0000","Виртуальные приводы выключены.","info");render();});
  $("resetBtn").addEventListener("click",resetDrives);
  $("estopBtn").addEventListener("click",emergencyStop);
  $("stopBtn").addEventListener("click",()=>{stopProgram("Программа остановлена кнопкой STOP.");addMessage("0000","Программа остановлена кнопкой STOP.","info");});
  $("hardwareStop").addEventListener("click",()=>{stopProgram("Программа остановлена кнопкой STOP.");addMessage("0000","Программа остановлена кнопкой STOP.","info");});
  $("startBtn").addEventListener("click",()=>runProgram(false));
  $("hardwareStart").addEventListener("click",()=>runProgram(false));
  $("pauseBtn").addEventListener("click",togglePause);
  $("stepBtn").addEventListener("click",()=>runProgram(true));
  $("hardwareBack").addEventListener("click",()=>{stopProgram("Переход на предыдущую строку.");state.currentLine=Math.max(0,state.currentLine-1);renderProgram();render();focusProgramLine();});
  $("ackBtn").addEventListener("click",()=>{state.messages=[];renderMessages();$("messageCount").textContent="0";footer("Сообщения подтверждены в симуляторе");});
  window.addEventListener("weldguide:inputschange",()=>renderOutputs());
  $("ioList").addEventListener("click",e=>{
    const button=e.target.closest("[data-hmi-input]");
    if(!button)return;
    const n=Number(button.dataset.hmiInput);
    if(!Number.isInteger(n)||n<1||n>16)return;
    state.inputs=state.inputs||Object.fromEntries(Array.from({length:16},(_,i)=>[i+1,false]));
    state.inputs[n]=!state.inputs[n];
    render();
    window.dispatchEvent(new CustomEvent("weldguide:inputschange",{detail:{number:n,value:state.inputs[n]}}));
    addMessage("0000","Виртуальный вход $IN["+n+"] = "+(state.inputs[n]?"TRUE":"FALSE")+".","info");
    footer("I/O · $IN["+n+"] = "+(state.inputs[n]?"TRUE":"FALSE"));
  });
  $("enterKey").addEventListener("click",()=>{$("yellowEnter").click();});
  $("yellowEnter").addEventListener("click",()=>{
    if(!$("editorArea").classList.contains("hidden")){
      const t=$("programEditor"),start=t.selectionStart,end=t.selectionEnd;
      t.setRangeText("\n",start,end,"end");
      t.focus();
      updateCursorStatus();
      footer("Перенос строки вставлен в редактор");
    }else if(state.view==="messages"){
      $("ackBtn").click();
    }else if(state.view==="program"){
      openProgramEditor();
    }else{
      footer("ENTER · подтверждено окно "+state.view.toUpperCase());
    }
  });
  document.querySelectorAll(".arrow-pad button").forEach(b=>b.addEventListener("click",()=>{
    const direction=b.dataset.arrow;
    if(!$("editorArea").classList.contains("hidden")){
      moveEditorCaret(direction);
      footer("Курсор редактора: "+$("programCursorStatus").textContent);
      return;
    }
    if(direction==="up")state.currentLine=Math.max(0,state.currentLine-1);
    if(direction==="down")state.currentLine=Math.min(state.programLines.length-1,state.currentLine+1);
    if(direction==="left"||direction==="right"){
      const views=["program","position","io","messages"];
      const index=Math.max(0,views.indexOf(state.view));
      const delta=direction==="left"?-1:1;
      setView(views[(index+delta+views.length)%views.length]);
    }
    renderProgram();render();focusProgramLine();footer("Навигация KSS · "+$("programCursorStatus").textContent);
  }));
  document.querySelectorAll(".jog").forEach(b=>{
    const down=e=>{e.preventDefault();if(b._jogActive)return;startJog(Number(b.dataset.axis),Number(b.dataset.dir),b);};
    const up=e=>{e.preventDefault();endJog(b);};
    b.addEventListener("pointerdown",down);b.addEventListener("pointerup",up);b.addEventListener("pointerleave",up);b.addEventListener("pointercancel",up);
    b.addEventListener("contextmenu",e=>e.preventDefault());
  });
  window.addEventListener("pointerup",()=>{if(state.motionTimer!==null)endJog();});
  $("loadExampleBtn").addEventListener("click",loadSelectedExample);
  $("exampleSelect").addEventListener("change",()=>{$("exampleDescription").textContent=(PROGRAM_META[$("exampleSelect").value]||PROGRAM_META.default).description;});
  $("editProgramBtn").addEventListener("click",openProgramEditor);
  $("programCode").addEventListener("click",e=>{
    if(!$("editorArea").classList.contains("hidden"))return;
    const line=e.target.closest(".line");
    if(!line)return;
    state.currentLine=Array.prototype.indexOf.call($("programCode").children,line);
    renderProgram();render();focusProgramLine();
    footer("Выбрана строка KRL "+String(state.currentLine+1).padStart(2,"0"));
  });
  const cursorEditor=$("programEditor");
  ["input","keyup","click","select","mouseup"].forEach(eventName=>cursorEditor.addEventListener(eventName,updateCursorStatus));
  $("importProgramBtn").addEventListener("click",()=>$("importProgramFile").click());
  $("exportProgramBtn").addEventListener("click",exportProgram);
  $("importProgramFile").addEventListener("change",e=>{
    importProgramFile(e.target.files&&e.target.files[0]);
    e.target.value="";
  });
  $("applyProgramBtn").addEventListener("click",applyProgram);
  $("cancelEditBtn").addEventListener("click",()=>{$("editorArea").classList.add("hidden");$("programEditor").value=state.programLines.join("\n");updateCursorStatus();});
  $("saveProgramBtn").addEventListener("click",()=>{try{localStorage.setItem("wg_krl_program",state.programLines.join("\n"));footer("Программа сохранена на устройстве");addMessage("0000","Программа сохранена локально.","info");}catch(_){addMessage("0002","Не удалось сохранить программу в хранилище.","error");}});
  document.querySelectorAll("[data-load-preset]").forEach(b=>b.addEventListener("click",()=>{
    const key=b.dataset.loadPreset;
    if(!PROGRAM_PRESETS[key])return;
    setPage("simulator");
    $("exampleSelect").value=key;
    loadSelectedExample();
    footer("Загружен практический сценарий: "+PROGRAM_META[key].name+". Выбери AUT, включи виртуальные приводы и нажми START.");
    showSpotlightCue("#programCode","Пример загружен","Пример уже находится на экране пульта. Посмотри строки и описание над кодом. Здесь нажимать START пока не нужно: сначала проверь программу.");

  }));
  document.querySelectorAll("[data-open-program]").forEach(b=>b.addEventListener("click",()=>{
    const key=b.dataset.openProgram||"default";
    const selected=PROGRAM_PRESETS[key]||PROGRAM_PRESETS.default;
    state.programLines=[...selected];
    state.currentLine=0;
    try{localStorage.setItem("wg_krl_program",state.programLines.join("\n"));}catch(_){}
    renderProgram();
    setPage("simulator");
    setView("program");
    openProgramEditor();
    addMessage("0000","Загружен учебный шаблон: "+key+". Проверьте код перед запуском.","info");
    showSpotlightCue("#programEditor","Шаблон открыт в редакторе","Пример уже открыт. Подсвеченное поле показывает, где редактировать KRL. Чтобы сохранить правки, нажми «Применить код», затем «Сохранить».");

  }));
  $("resetSimBtn").addEventListener("click",()=>{
    stopProgram("Симулятор сброшен.");stopJog();
    state.mode="T1";state.ov=10;state.estop=false;state.drives=false;state.paused=false;state.currentLine=0;state.outputs={1:false,2:false,3:false};state.inputs=Object.fromEntries(Array.from({length:16},(_,i)=>[i+1,false]));state.axes=[...ROBOT_PROFILE.homeAxes];state.cart=KINEMATICS.forward(state.axes).pose;if(state.camera){state.camera.yaw=-Math.PI/4;state.camera.zoom=1;persistCamera();}try{localStorage.setItem("wg_axis_values",JSON.stringify(state.axes));localStorage.setItem("wg_cart_values",JSON.stringify(state.cart));}catch(_){}window.dispatchEvent(new CustomEvent("weldguide:inputschange",{detail:{reset:true}}));state.frame="JOINT";state.messages=[];
    $("editorArea").classList.add("hidden");setView("program");renderProgram();
    addMessage("0000","Симулятор сброшен к исходным значениям.","info");render();
  });
  $("pendant3dBtn").addEventListener("click",()=>{
    const pendant=document.querySelector(".pendant");
    const enabled=!pendant.classList.contains("view-3d");
    pendant.classList.toggle("view-3d",enabled);
    $("pendant3dBtn").setAttribute("aria-pressed",String(enabled));
    $("pendant3dBtn").classList.toggle("active",enabled);
    footer(enabled?"Включён перспективный 3D-вид корпуса пульта.":"Обычный вид пульта.");
  });
  $("pendantResetViewBtn").addEventListener("click",()=>{
    document.querySelector(".pendant").classList.remove("view-3d");
    $("pendant3dBtn").setAttribute("aria-pressed","false");
    $("pendant3dBtn").classList.remove("active");
    footer("Ракурс пульта сброшен.");
  });
  // Touch-friendly camera: one finger/mouse orbits; two fingers pinch to zoom.
  const robotViewport=$("robotCanvas");
  let cameraDrag=null, pinchStart=null;
  const cameraPointers=new Map();
  const pointerDistance=(a,b)=>Math.hypot(a.x-b.x,a.y-b.y);
  robotViewport.addEventListener("pointerdown",e=>{
    cameraPointers.set(e.pointerId,{x:e.clientX,y:e.clientY});
    try{robotViewport.setPointerCapture(e.pointerId);}catch(_){}
    if(cameraPointers.size>=2){
      const pts=[...cameraPointers.values()].slice(0,2);
      pinchStart={distance:Math.max(1,pointerDistance(pts[0],pts[1])),zoom:state.camera.zoom};
      cameraDrag=null;
    }else{
      cameraDrag={id:e.pointerId,x:e.clientX,y:e.clientY,yaw:state.camera.yaw,zoom:state.camera.zoom};
    }
  });
  robotViewport.addEventListener("pointermove",e=>{
    if(!cameraPointers.has(e.pointerId))return;
    cameraPointers.set(e.pointerId,{x:e.clientX,y:e.clientY});
    if(cameraPointers.size>=2&&pinchStart){
      const pts=[...cameraPointers.values()].slice(0,2);
      const distance=pointerDistance(pts[0],pts[1]);
      state.camera.zoom=clamp(pinchStart.zoom*distance/pinchStart.distance,.72,1.22);
      renderRobot();
      footer("Масштаб 3D-робота · "+Math.round(state.camera.zoom*100)+"%");
      return;
    }
    if(!cameraDrag||cameraDrag.id!==e.pointerId)return;
    const dx=e.clientX-cameraDrag.x,dy=e.clientY-cameraDrag.y;
    state.camera.yaw=cameraDrag.yaw+dx*.009;
    state.camera.zoom=clamp(cameraDrag.zoom-dy*.0015,.72,1.22);
    renderRobot();
  });
  const releaseCameraDrag=e=>{
    if(e&&e.pointerId!==undefined)cameraPointers.delete(e.pointerId);
    else cameraPointers.clear();
    persistCamera();
    if(cameraPointers.size<2)pinchStart=null;
    if(cameraPointers.size===1){
      const [id,p]=[...cameraPointers.entries()][0];
      cameraDrag={id,x:p.x,y:p.y,yaw:state.camera.yaw,zoom:state.camera.zoom};
    }else cameraDrag=null;
  };
  robotViewport.addEventListener("pointerup",releaseCameraDrag);
  robotViewport.addEventListener("pointercancel",releaseCameraDrag);
  robotViewport.addEventListener("lostpointercapture",releaseCameraDrag);
  robotViewport.addEventListener("wheel",e=>{
    e.preventDefault();
    state.camera.zoom=clamp(state.camera.zoom+(e.deltaY<0?0.06:-0.06),0.72,1.22);
    renderRobot();
    persistCamera();
    footer("Масштаб 3D-робота · "+Math.round(state.camera.zoom*100)+"%");
  },{passive:false});
  document.querySelectorAll("[data-camera]").forEach(b=>b.addEventListener("click",()=>{
    switch(b.dataset.camera){
      case "left": state.camera.yaw-=Math.PI/12; break;
      case "right": state.camera.yaw+=Math.PI/12; break;
      case "zoom-in": state.camera.zoom=clamp(state.camera.zoom+0.1,0.72,1.22); break;
      case "zoom-out": state.camera.zoom=clamp(state.camera.zoom-0.1,0.72,1.22); break;
      case "reset": state.camera.yaw=-Math.PI/4;state.camera.zoom=1;break;
    }
    renderRobot();
    persistCamera();
    footer("Ракурс робота обновлён · "+Math.round(state.camera.zoom*100)+"%");
  }));
  // The six physical-looking +/- key pairs act as hold-to-jog keys, as on a training pendant.
  document.querySelectorAll("[data-status-key]").forEach(b=>{
    const down=e=>{e.preventDefault();if(b._jogActive)return;const value=b.dataset.statusKey;startJog(Number(value.slice(0,-1)),value.endsWith("+")?1:-1,b);try{b.setPointerCapture(e.pointerId);}catch(_){};};
    const up=e=>{if(e)e.preventDefault();if(b._jogActive)endJog(b);};
    b.addEventListener("pointerdown",down);b.addEventListener("pointerup",up);b.addEventListener("pointercancel",up);b.addEventListener("lostpointercapture",up);
    b.addEventListener("contextmenu",e=>e.preventDefault());
  });
  $("fullscreenBtn").addEventListener("click",async()=>{
    try{if(!document.fullscreenElement)await document.documentElement.requestFullscreen();else await document.exitFullscreen();}
    catch(_){footer("Полноэкранный режим недоступен на этом устройстве");}
  });
  // Hardware keyboard: physical-looking keys enter text, navigate KSS windows and edit KRL.
  document.querySelectorAll("[data-kbd]").forEach(button=>button.addEventListener("click",()=>{
    const code=button.dataset.kbd;
    let editorOpen=!$("editorArea").classList.contains("hidden");
    if(code==="ESC"){
      if(editorOpen)$("cancelEditBtn").click();
      else setView("messages");
      footer("ESC · возврат из текущего действия");
      return;
    }
    if(/^F(?:1|2|3|4|5|6|10|12)$/.test(code)){
      if(!editorOpen)navigateFunctionKey(code);
      else footer(code+" · экранная функциональная клавиша");
      return;
    }
    if(!editorOpen){
      openProgramEditor();
      editorOpen=!$("editorArea").classList.contains("hidden");
    }
    if(!editorOpen)return;
    const t=$("programEditor");
    t.focus();
    const start=t.selectionStart,end=t.selectionEnd;
    if(code==="SHIFT"){
      state.keyboardShift=!state.keyboardShift;
      document.querySelectorAll('[data-kbd="SHIFT"]').forEach(k=>k.classList.toggle("active",state.keyboardShift));
      footer(state.keyboardShift?"SHIFT включён: следующий буквенный символ будет строчным.":"SHIFT выключен: буквенный ввод заглавными.");
      return;
    }
    if(code==="BKSP"||code==="DEL"){
      if(start!==end)t.setRangeText("",start,end,"end");
      else if(code==="BKSP"&&start>0)t.setRangeText("",start-1,end,"end");
      else if(code==="DEL"&&start<t.value.length)t.setRangeText("",start,start+1,"end");
      updateCursorStatus();
      return;
    }
    if(code==="ENTER"){
      t.setRangeText("\n",start,end,"end");
      updateCursorStatus();
      return;
    }
    if(["CTRL","ALT","STR"].includes(code)){
      footer("Клавиша "+code+" показана для знакомства с раскладкой; сочетания клавиш в учебном редакторе не реализованы.");
      return;
    }
    let value=code==="SPACE"?" ":code==="DOT"?".":code==="MINUS"?"-":code;
    if(state.keyboardShift&&/^[A-Z]$/.test(value)){
      value=value.toLowerCase();
      state.keyboardShift=false;
      document.querySelectorAll('[data-kbd="SHIFT"]').forEach(k=>k.classList.remove("active"));
    }
    t.setRangeText(value,start,end,"end");
    updateCursorStatus();
  }));

  try{
    try{localStorage.removeItem("wg_progress");}catch(_){}
    const saved=localStorage.getItem("wg_krl_program");
    if(saved){const lines=saved.replace(/\r/g,"").split("\n");const error=validateProgram(lines);if(!error)state.programLines=lines;else addMessage("0004","Сохранённая программа отклонена: "+error,"error");}
    const motionProfileKey="wg_motion_profile_version";
    const currentMotionProfile=ROBOT_PROFILE.id+":"+ROBOT_PROFILE.dataVersion;
    let previousMotionProfile=null;
    try{previousMotionProfile=localStorage.getItem(motionProfileKey);}catch(_){}
    if(previousMotionProfile!==currentMotionProfile){
      // Retune only the virtual robot pose/cart data; preserve lessons, KRL edits, and progress.
      state.axes=[...ROBOT_PROFILE.homeAxes];
      state.cart=KINEMATICS.forward(state.axes).pose;
      persistAxes();persistCart();
      try{localStorage.setItem(motionProfileKey,currentMotionProfile);}catch(_){}
    }else{
      const savedAxes=JSON.parse(localStorage.getItem("wg_axis_values")||"null");
      if(Array.isArray(savedAxes)&&savedAxes.length===6&&savedAxes.every(Number.isFinite)){
        state.axes=savedAxes.map((v,i)=>clamp(v,limits[i][0],limits[i][1]));
      }
      // Cartesian coordinates are derived from the same FK used by the WebGL scene.
      state.cart=KINEMATICS.forward(state.axes).pose;
      persistCart();
    }
    // The pendant is the primary workspace. Always reopen it instead of restoring
    // a stale guide/practice page that can make the KCP appear to have disappeared.
    setPage("simulator");
    const savedGuide=(()=>{try{return JSON.parse(localStorage.getItem("wg_guided_lesson")||"null");}catch(_){return null;}})();
    if(savedGuide&&typeof savedGuide.id==="string"&&GUIDED_LESSONS[savedGuide.id]&&Array.isArray(GUIDED_LESSONS[savedGuide.id].steps)&&GUIDED_LESSONS[savedGuide.id].steps.length){
      const savedLesson=GUIDED_LESSONS[savedGuide.id];
      activeGuidedLesson={id:savedGuide.id,title:savedLesson.title,steps:savedLesson.steps,startOrientation:savedGuide.startOrientation||state.appOrientation};
      activeGuideStep=clamp(Number.isInteger(savedGuide.step)?savedGuide.step:0,0,savedLesson.steps.length-1);
      setPage("simulator");
      if(typeof savedGuide.view==="string"&&[...document.querySelectorAll(".hmi-tab")].some(button=>button.dataset.view===savedGuide.view))setView(savedGuide.view);
    }
  }catch(_){}
  renderProgram();render();
  renderMessages();
  addMessage("0000","Учебная среда запущена. Робот не подключён.","info");
  if(activeGuidedLesson)renderGuideStep();
  window.WeldGuideApp = { state, render, addMessage, footer, stopJog, emergencyStop, resetDrives, limits };
})();
