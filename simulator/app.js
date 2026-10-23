(() => {
  "use strict";
  const $ = (id) => document.getElementById(id);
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
      "DEF CELL_READY()",
      "  BAS(#INITMOV, 0)",
      "  $OUT[1] = FALSE",
      "  $OUT[2] = FALSE",
      "  $OUT[3] = FALSE",
      "  WAIT SEC 0.5",
      "  $OUT[3] = TRUE",
      "  WAIT SEC 0.5",
      "  $OUT[3] = FALSE",
      "END"
    ]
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
    "cell-ready":{name:"CELL_READY.SRC",description:"Учебная подготовка: сбросить три виртуальных сигнала, выдержать паузу и кратко включить сигнал готовности OUT 3."}
  };
  const state = {
    mode:"T1", ov:10, estop:false, drives:false, running:false, paused:false,
    activeAxis:null, deadman:false, frame:"JOINT", view:"program", coordMode:"axis",
    currentLine:0, messages:[], outputs:{1:false,2:false,3:false},
    axes:[0,90,-90,0,0,0], cart:[500,0,600,0,0,0],
    programLines:[...DEFAULT_PROGRAM], keyboardShift:false,
    motionTimer:null, runTimer:null, runToken:0,
    camera:{yaw:-Math.PI/4,zoom:1}
  };
  // Approximate classroom limits for a KR 16-class arm; not controller calibration data.
  const limits = [[-185,185],[-5,155],[-350,75],[-350,350],[-125,125],[-350,350]];
  const clamp = (n,min,max)=>Math.max(min,Math.min(max,n));
  function persistAxes(){try{localStorage.setItem("wg_axis_values",JSON.stringify(state.axes));}catch(_){}}
  function persistCart(){try{localStorage.setItem("wg_cart_values",JSON.stringify(state.cart));}catch(_){}}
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
    const labels={1:"Зажим · условно",2:"Индикатор цикла · условно",3:"Готовность · условно"};
    $("ioList").innerHTML=Object.entries(state.outputs).map(([n,on])=>'<div class="io-row"><span><i class="io-light '+(on?'on':'')+'"></i><span class="io-label">$OUT['+n+'] <small>'+escapeHtml(labels[n]||"Виртуальный сигнал")+'</small></span></span><b>'+(on?'TRUE':'FALSE')+'</b></div>').join("");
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
    const base=project({x:0,y:0,z:0});
    ctx.save();ctx.fillStyle="#0008";ctx.beginPath();ctx.ellipse(base.x+4,base.y-1,44,12,0,0,Math.PI*2);ctx.fill();ctx.restore();
    // Approximate six-axis pose from the training sliders. Angles/lengths are illustrative.
    const a1=rad(state.axes[0]);
    const shoulderAngle=rad(state.axes[1]-55);
    const elbowAngle=rad(state.axes[2]+90-60);
    const foreAngle=shoulderAngle+elbowAngle;
    const wristAngle=foreAngle+rad(state.axes[4]);
    const dir=(length,angle,heading,z)=>({x:length*Math.cos(angle)*Math.cos(heading),y:length*Math.cos(angle)*Math.sin(heading),z:length*Math.sin(angle)});
    const add=(p,v)=>({x:p.x+v.x,y:p.y+v.y,z:p.z+v.z});
    const p0={x:0,y:0,z:17};
    const p1={x:0,y:0,z:43};
    const p2={x:0,y:0,z:69};
    const cartShift={x:(state.cart[0]-500)*.12,y:state.cart[1]*.12,z:(state.cart[2]-600)*.12};
    let p3=add(p2,dir(78,shoulderAngle,a1,0));
    let p4=add(p3,dir(66,foreAngle,a1+rad(state.axes[3])*.12,0));
    const toolHeading=a1+rad(state.axes[5])*.16+rad(state.cart[5])*.12;
    let p5=add(p4,dir(28,wristAngle+rad(state.cart[4])*.12,toolHeading,0));
    p3=add(p3,cartShift);p4=add(p4,cartShift);p5=add(p5,cartShift);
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
    // vertical shoulder pedestal / housing
    link(p1,p2,23);
    link(p2,p3,23);
    link(p3,p4,19);
    link(p4,p5,12);
    // A dark cable loop along the forearm, clipped visually as a twin routed cable.
    const q3=project(p3),q4=project(p4);
    ctx.save();ctx.strokeStyle="#252b30";ctx.lineWidth=3;ctx.lineCap="round";ctx.beginPath();
    ctx.moveTo(q3.x-5,q3.y+5);ctx.quadraticCurveTo((q3.x+q4.x)/2-12,(q3.y+q4.y)/2+12,q4.x-4,q4.y+4);ctx.stroke();
    ctx.strokeStyle="#77838a";ctx.lineWidth=1;ctx.beginPath();ctx.moveTo(q3.x-6,q3.y+4);ctx.quadraticCurveTo((q3.x+q4.x)/2-13,(q3.y+q4.y)/2+11,q4.x-5,q4.y+3);ctx.stroke();ctx.restore();
    joint(p1,9,"A1",0,-15);joint(p2,14,"A2",-1,-19);joint(p3,12,"A3",0,-17);joint(p4,9,"A4",1,-13);joint(p5,6,"A5",9,-9);
    // Simple tool flange and welding torch silhouette.
    const tip=project(p5);
    const flangeGrad=ctx.createLinearGradient(tip.x-5,tip.y-3,tip.x+8,tip.y+7);
    flangeGrad.addColorStop(0,"#dce3e8");flangeGrad.addColorStop(.5,"#75838f");flangeGrad.addColorStop(1,"#36424d");
    ctx.save();ctx.strokeStyle="#17212a";ctx.lineWidth=8;ctx.lineCap="round";ctx.beginPath();ctx.moveTo(tip.x,tip.y);ctx.lineTo(tip.x+9,tip.y+10);ctx.stroke();
    ctx.strokeStyle=flangeGrad;ctx.lineWidth=5;ctx.beginPath();ctx.moveTo(tip.x,tip.y);ctx.lineTo(tip.x+9,tip.y+10);ctx.stroke();
    ctx.strokeStyle="#c5d0d8";ctx.lineWidth=2;ctx.beginPath();ctx.moveTo(tip.x+8,tip.y+9);ctx.lineTo(tip.x+20,tip.y+13);ctx.stroke();
    ctx.fillStyle="#f4ad36";ctx.beginPath();ctx.arc(tip.x+21,tip.y+13,2.2,0,Math.PI*2);ctx.fill();
    // TCP marker
    ctx.strokeStyle="#6ee7ba";ctx.lineWidth=1.2;ctx.beginPath();ctx.moveTo(tip.x+13,tip.y+7);ctx.lineTo(tip.x+29,tip.y+19);ctx.moveTo(tip.x+20,tip.y+6);ctx.lineTo(tip.x+20,tip.y+22);ctx.stroke();
    ctx.restore();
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
    $("estopBtn").classList.toggle("active",state.estop);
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
  function setMode(mode){
    state.mode=mode;
    if(mode==="AUT"||mode==="AUT EXT"){state.drives=false;stopJog();}
    addMessage("0000","Режим установлен: "+mode,"info");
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
      const values=jointMode?state.axes:state.cart;
      const rate=(state.ov/100)*(jointMode||axis>=4?1.4:3.0);
      const [min,max]=jointMode?limits[axis-1]:[[-1000,1000],[-1000,1000],[0,1800],[-360,360],[-180,180],[-360,360]][axis-1];
      const next=clamp(values[axis-1]+dir*rate,min,max);
      if(next===values[axis-1]){
        stopJog();
        const itemLabel=jointMode?"A"+axis:["X","Y","Z","A","B","C"][axis-1];
        addMessage("0000","Достигнут учебный предел "+(jointMode?"оси ":"координаты ")+itemLabel+".","info");
        return;
      }
      values[axis-1]=next;
      if(jointMode)persistAxes();else persistCart();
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
    if(state.runTimer!==null){clearTimeout(state.runTimer);state.runTimer=null;}
    stopJog();
    render();
    footer(message);
  }
  function emergencyStop(){
    state.estop=!state.estop;
    if(state.estop){
      state.drives=false;
      stopProgram("E-STOP: виртуальный останов активен.");
      addMessage("1025","E-STOP нажат в симуляторе.","error");
    }else{
      addMessage("0000","E-STOP сброшен только в симуляторе. Проверьте состояние перед продолжением.","info");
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
      const tick=()=>{
        if(token!==state.runToken||state.estop){state.runTimer=null;resolve(false);return;}
        const now=performance.now();
        if(!state.paused)remaining-=now-previous;
        previous=now;
        if(remaining<=0){state.runTimer=null;resolve(true);return;}
        state.runTimer=setTimeout(tick,35);
      };
      state.runTimer=setTimeout(tick,35);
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
    if(output){
      const n=Number(output[1]);
      if(n<1||n>64){addMessage("0004","$OUT допускает номера 1–64 в учебном режиме.","error");return false;}
      state.outputs[n]=output[2].toUpperCase()==="TRUE";
    }else if(/^WAIT\s+SEC\b/i.test(line)){
      const m=line.match(/^WAIT\s+SEC\s+([\d.]+)/i);
      if(!m||!Number.isFinite(Number(m[1]))){addMessage("0004","Проверь формат WAIT SEC: например WAIT SEC 1.","error");return false;}
      const seconds=clamp(Number(m[1]),0,5);
      render();return await delay(seconds*1000,token);
    }else if(/^PTP\s+(?:HOME|P1|P2)\b/i.test(line)){
      // Interpolate between illustrative waypoints; not real KUKA kinematics or a collision-checked path.
      const name=line.match(/^PTP\s+(HOME|P1|P2)\b/i)[1].toUpperCase();
      const waypoints={
        HOME:{axes:[0,90,-90,0,0,0],cart:[500,0,600,0,0,0]},
        P1:{axes:[20,65,-75,0,20,0],cart:[550,120,500,0,20,0]},
        P2:{axes:[-25,45,-50,25,-15,35],cart:[620,-80,430,15,-15,35]}
      };
      const target=waypoints[name].axes,cartTarget=waypoints[name].cart;
      const startAxes=[...state.axes],startCart=[...state.cart];
      const duration=clamp(70000/Math.max(1,state.ov),650,1800);
      const frames=24;
      for(let n=1;n<=frames;n++){
        if(token!==state.runToken||state.estop)return false;
        const t=n/frames,eased=t*t*(3-2*t);
        state.axes=target.map((v,i)=>startAxes[i]+(v-startAxes[i])*eased);
        state.cart=cartTarget.map((v,i)=>startCart[i]+(v-startCart[i])*eased);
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
      if(!ok||token!==state.runToken||state.estop)return;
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
    $("editorArea").classList.remove("hidden");
    $("programEditor").focus();
    updateCursorStatus();
    footer("Редактор учебного кода открыт");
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
      return "Строка "+(i+1)+" не поддерживается учебным интерпретатором. Доступны DEF/END, BAS(#INITMOV, 0), $OUT[n], WAIT SEC до 5 секунд и учебные PTP HOME/P1/P2.";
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
  function updateProgress(){
    const boxes=[...document.querySelectorAll("[data-task]")];
    const done=boxes.filter(b=>b.checked).length;
    $("progressBadge").textContent=done+" / "+boxes.length;
    $("progressBar").style.width=(done/boxes.length*100)+"%";
    try{localStorage.setItem("wg_progress",JSON.stringify(boxes.filter(b=>b.checked).map(b=>b.dataset.task)));}catch(_){}
  }

  // Top-level application navigation: guide, simulator and reference all work offline.
  document.querySelectorAll(".app-tab").forEach(b=>b.addEventListener("click",()=>setPage(b.dataset.page)));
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
  $("modeKnob").addEventListener("click",()=>{const modes=["T1","T2","AUT","AUT EXT"];setMode(modes[(modes.indexOf(state.mode)+1)%modes.length]);});
  const deadman=$("deadmanBtn");
  const releaseDeadman=()=>{if(!state.deadman)return;state.deadman=false;stopJog();render();};
  deadman.addEventListener("pointerdown",e=>{e.preventDefault();state.deadman=true;try{deadman.setPointerCapture(e.pointerId);}catch(_){}render();});
  deadman.addEventListener("pointerup",releaseDeadman);
  deadman.addEventListener("pointercancel",releaseDeadman);
  deadman.addEventListener("lostpointercapture",releaseDeadman);
  window.addEventListener("blur",releaseDeadman);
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
  }));
  document.querySelectorAll("[data-task]").forEach(b=>b.addEventListener("change",updateProgress));
  $("clearProgressBtn").addEventListener("click",()=>{document.querySelectorAll("[data-task]").forEach(b=>b.checked=false);updateProgress();});
  $("resetSimBtn").addEventListener("click",()=>{
    stopProgram("Симулятор сброшен.");stopJog();
    state.mode="T1";state.ov=10;state.estop=false;state.drives=false;state.paused=false;state.currentLine=0;state.outputs={1:false,2:false,3:false};state.axes=[0,90,-90,0,0,0];state.cart=[500,0,600,0,0,0];try{localStorage.setItem("wg_axis_values",JSON.stringify(state.axes));localStorage.setItem("wg_cart_values",JSON.stringify(state.cart));}catch(_){}state.frame="JOINT";state.messages=[];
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
  // Drag directly on the offline robot viewport to orbit its camera; keep vertical page scrolling available.
  const robotViewport=$("robotCanvas");
  let cameraDrag=null;
  robotViewport.addEventListener("pointerdown",e=>{
    cameraDrag={id:e.pointerId,x:e.clientX,y:e.clientY,yaw:state.camera.yaw,zoom:state.camera.zoom};
    try{robotViewport.setPointerCapture(e.pointerId);}catch(_){}
  });
  robotViewport.addEventListener("pointermove",e=>{
    if(!cameraDrag||cameraDrag.id!==e.pointerId)return;
    const dx=e.clientX-cameraDrag.x,dy=e.clientY-cameraDrag.y;
    state.camera.yaw=cameraDrag.yaw+dx*.009;
    state.camera.zoom=clamp(cameraDrag.zoom-dy*.0015,.72,1.22);
    renderRobot();
  });
  const releaseCameraDrag=e=>{if(cameraDrag&&(!e||cameraDrag.id===e.pointerId))cameraDrag=null;};
  robotViewport.addEventListener("pointerup",releaseCameraDrag);
  robotViewport.addEventListener("pointercancel",releaseCameraDrag);
  robotViewport.addEventListener("lostpointercapture",releaseCameraDrag);
  document.querySelectorAll("[data-camera]").forEach(b=>b.addEventListener("click",()=>{
    switch(b.dataset.camera){
      case "left": state.camera.yaw-=Math.PI/12; break;
      case "right": state.camera.yaw+=Math.PI/12; break;
      case "zoom-in": state.camera.zoom=clamp(state.camera.zoom+0.1,0.72,1.22); break;
      case "zoom-out": state.camera.zoom=clamp(state.camera.zoom-0.1,0.72,1.22); break;
      case "reset": state.camera.yaw=-Math.PI/4;state.camera.zoom=1;break;
    }
    renderRobot();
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
  document.querySelectorAll(".keyboard button,.numeric-cluster button,.status-keys button").forEach(b=>b.addEventListener("click",()=>{
    if($("editorArea").classList.contains("hidden"))return;
    const t=$("programEditor"),key=b.textContent.trim();
    if(key==="SHIFT"){
      state.keyboardShift=!state.keyboardShift;
      document.querySelectorAll(".keyboard button").forEach(k=>{
        if(k.textContent.trim()==="SHIFT")k.classList.toggle("active",state.keyboardShift);
      });
      footer(state.keyboardShift?"SHIFT включён: следующий символ будет строчным.":"SHIFT выключен.");
      t.focus();
      return;
    }
    if(key==="DEL"){
      const start=t.selectionStart,end=t.selectionEnd;
      if(start!==end)t.setRangeText("",start,end,"end");
      else if(start>0)t.setRangeText("",start-1,end,"end");
      t.focus();
      updateCursorStatus();
      return;
    }
    if(["CTRL","ALT","STR"].includes(key)){
      footer("Клавиша "+key+" показана для обучения; функция-модификатор не реализована.");
      t.focus();
      return;
    }
    if(key==="ENTER"){
      const start=t.selectionStart,end=t.selectionEnd;
      t.setRangeText("\n",start,end,"end");
      t.focus();
      updateCursorStatus();
      return;
    }
    let value=key==="SPACE"?" ":key;
    if(state.keyboardShift&&/^[A-Z]$/.test(value)){
      value=value.toLowerCase();
      state.keyboardShift=false;
      document.querySelectorAll(".keyboard button").forEach(k=>{
        if(k.textContent.trim()==="SHIFT")k.classList.remove("active");
      });
    }
    const start=t.selectionStart,end=t.selectionEnd;
    t.setRangeText(value,start,end,"end");
    t.focus();
    updateCursorStatus();
  }));

  try{
    const saved=localStorage.getItem("wg_krl_program");
    if(saved){const lines=saved.replace(/\r/g,"").split("\n");const error=validateProgram(lines);if(!error)state.programLines=lines;else addMessage("0004","Сохранённая программа отклонена: "+error,"error");}
    const done=JSON.parse(localStorage.getItem("wg_progress")||"[]");
    document.querySelectorAll("[data-task]").forEach(b=>b.checked=done.includes(b.dataset.task));
    const savedAxes=JSON.parse(localStorage.getItem("wg_axis_values")||"null");
    if(Array.isArray(savedAxes)&&savedAxes.length===6&&savedAxes.every(Number.isFinite)){
      state.axes=savedAxes.map((v,i)=>clamp(v,limits[i][0],limits[i][1]));
    }
    const savedCart=JSON.parse(localStorage.getItem("wg_cart_values")||"null");
    const cartLimits=[[-1000,1000],[-1000,1000],[0,1800],[-360,360],[-180,180],[-360,360]];
    if(Array.isArray(savedCart)&&savedCart.length===6&&savedCart.every(Number.isFinite)){
      state.cart=savedCart.map((v,i)=>clamp(v,cartLimits[i][0],cartLimits[i][1]));
    }
    const active=localStorage.getItem("wg_active_page");
    if(active&&document.getElementById("page-"+active))setPage(active);
  }catch(_){}
  renderProgram();render();
  renderMessages();
  updateProgress();
  addMessage("0000","Учебная среда запущена. Робот не подключён.","info");
})();