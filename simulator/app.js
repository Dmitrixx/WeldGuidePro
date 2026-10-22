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
      "  PTP P1",
      "  WAIT SEC 0.5",
      "END"
    ]
  };
  const state = {
    mode:"T1", ov:10, estop:false, drives:false, running:false,
    activeAxis:null, frame:"JOINT", view:"program", coordMode:"axis",
    currentLine:0, messages:[], outputs:{1:false,2:false,3:false},
    axes:[0,90,-90,0,0,0], programLines:[...DEFAULT_PROGRAM], keyboardShift:false,
    motionTimer:null, runTimer:null, runToken:0
  };
  // Approximate classroom limits for a KR 16-class arm; not controller calibration data.
  const limits = [[-185,185],[-5,155],[-350,75],[-350,350],[-125,125],[-350,350]];
  const clamp = (n,min,max)=>Math.max(min,Math.min(max,n));
  function persistAxes(){try{localStorage.setItem("wg_axis_values",JSON.stringify(state.axes));}catch(_){}}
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
  }
  function renderOutputs(){
    $("ioList").innerHTML=Object.entries(state.outputs).map(([n,on])=>'<div class="io-row"><span><i class="io-light '+(on?'on':'')+'"></i>$OUT['+n+']</span><b>'+(on?'TRUE':'FALSE')+'</b></div>').join("");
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
    $("runStatus").textContent=state.running?"RUN":"STOP";
    $("runStatus").classList.toggle("run",state.running);
    $("runStatus").classList.toggle("stop",!state.running);
    $("sideAxis").textContent=state.activeAxis?"A"+state.activeAxis:"—";
    $("sideAxis").style.color=state.activeAxis?"var(--orange)":"";
    $("stateText").textContent=state.estop?"Аварийный стоп активен":state.running?"Выполняется тестовая программа":state.drives?"Виртуальные приводы включены":"Готов к обучению";
    $("stateDot").className="state-dot"+(state.estop?" error":state.running||state.drives?"":" warning");
    $("frameText").textContent="Система координат: "+state.frame;
    $("runText").textContent=state.running?"Программа выполняется":"Программа остановлена";
    state.axes.forEach((v,i)=>$("a"+(i+1)).textContent=v.toFixed(1)+"°");
    $("x").textContent=(500+state.axes[0]*2).toFixed(0)+" mm";
    $("y").textContent=(state.axes[1]*3).toFixed(0)+" mm";
    $("z").textContent=(600+state.axes[2]*1.5).toFixed(0)+" mm";
    $("ca").textContent=state.axes[3].toFixed(1)+"°";
    $("cb").textContent=state.axes[4].toFixed(1)+"°";
    $("cc").textContent=state.axes[5].toFixed(1)+"°";
    $("modeSelect").value=state.mode;
    $("estopBtn").classList.toggle("active",state.estop);
    document.querySelectorAll(".frame").forEach(b=>b.classList.toggle("selected",b.dataset.frame===state.frame));
    document.querySelectorAll(".program-code .line").forEach((el,i)=>el.classList.toggle("current",i===state.currentLine));
    renderOutputs();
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
    if(!state.drives){blockMovement("Включи виртуальные приводы кнопкой I / RESET.");return;}
    stopJog();
    state.activeAxis=axis;
    button.classList.add("pressed");button._jogActive=true;
    const tick=()=>{
      if(state.activeAxis!==axis||state.estop||!state.drives||!button._jogActive){stopJog();return;}
      const rate=(state.ov/100)*1.4;
      const [min,max]=limits[axis-1];
      const next=clamp(state.axes[axis-1]+dir*rate,min,max);
      if(next===state.axes[axis-1]){stopJog();addMessage("0000","Достигнут учебный предел оси A"+axis+".","info");return;}
      state.axes[axis-1]=next;
      persistAxes();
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
      state.runTimer=setTimeout(()=>{
        state.runTimer=null;
        resolve(token===state.runToken&&!state.estop);
      },ms);
    });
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
    }else if(/^PTP\s+P1\b/i.test(line)){
      // This is a visual placeholder, not actual KUKA kinematics or a calculated trajectory.
      const target=[20,65,-75,0,20,0];
      for(let n=1;n<=20;n++){
        if(token!==state.runToken||state.estop)return false;
        state.axes=state.axes.map((v,i)=>v+(target[i]-v)/(21-n));
        persistAxes();
        render();
        if(!(await delay(45,token)))return false;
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
      if(/^PTP\s+P1\s*$/i.test(line))continue;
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
      return "Строка "+(i+1)+" не поддерживается учебным интерпретатором. Доступны DEF/END, BAS(#INITMOV, 0), $OUT[n], WAIT SEC до 5 секунд и PTP P1.";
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
  document.querySelectorAll("[data-soft]").forEach(b=>b.addEventListener("click",()=>{setView(b.dataset.soft);footer("Выбрано окно: "+b.textContent);}));
  $("axisMode").addEventListener("click",()=>{state.coordMode="axis";$("axisMode").classList.add("selected");$("cartMode").classList.remove("selected");$("axisCoords").classList.remove("hidden");$("cartCoords").classList.add("hidden");});
  $("cartMode").addEventListener("click",()=>{state.coordMode="cart";$("cartMode").classList.add("selected");$("axisMode").classList.remove("selected");$("cartCoords").classList.remove("hidden");$("axisCoords").classList.add("hidden");});
  $("modeSelect").addEventListener("change",e=>setMode(e.target.value));
  $("modeKnob").addEventListener("click",()=>{const modes=["T1","T2","AUT","AUT EXT"];setMode(modes[(modes.indexOf(state.mode)+1)%modes.length]);});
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
  $("stepBtn").addEventListener("click",()=>runProgram(true));
  $("hardwareBack").addEventListener("click",()=>{stopProgram("Переход на предыдущую строку.");state.currentLine=Math.max(0,state.currentLine-1);renderProgram();render();});
  $("ackBtn").addEventListener("click",()=>{state.messages=[];renderMessages();$("messageCount").textContent="0";footer("Сообщения подтверждены в симуляторе");});
  $("enterKey").addEventListener("click",()=>{$("ackBtn").click();});
  $("yellowEnter").addEventListener("click",()=>{
    if(!$("editorArea").classList.contains("hidden")){
      const t=$("programEditor"),start=t.selectionStart,end=t.selectionEnd;
      t.setRangeText("\n",start,end,"end");
      t.focus();
      footer("Перенос строки вставлен в редактор");
    }else{
      footer("ENTER: подтверждение учебного действия");
    }
  });
  document.querySelectorAll(".arrow-pad button").forEach(b=>b.addEventListener("click",()=>{
    if(b.dataset.arrow==="up")state.currentLine=Math.max(0,state.currentLine-1);
    if(b.dataset.arrow==="down")state.currentLine=Math.min(state.programLines.length-1,state.currentLine+1);
    if(b.dataset.arrow==="left")setView("program");
    if(b.dataset.arrow==="right")setView("position");
    renderProgram();render();footer("Навигация по учебному экрану");
  }));
  document.querySelectorAll(".jog").forEach(b=>{
    const down=e=>{e.preventDefault();if(b._jogActive)return;startJog(Number(b.dataset.axis),Number(b.dataset.dir),b);};
    const up=e=>{e.preventDefault();endJog(b);};
    b.addEventListener("pointerdown",down);b.addEventListener("pointerup",up);b.addEventListener("pointerleave",up);b.addEventListener("pointercancel",up);
    b.addEventListener("contextmenu",e=>e.preventDefault());
  });
  window.addEventListener("pointerup",()=>{if(state.motionTimer!==null)endJog();});
  $("editProgramBtn").addEventListener("click",openProgramEditor);
  $("importProgramBtn").addEventListener("click",()=>$("importProgramFile").click());
  $("exportProgramBtn").addEventListener("click",exportProgram);
  $("importProgramFile").addEventListener("change",e=>{
    importProgramFile(e.target.files&&e.target.files[0]);
    e.target.value="";
  });
  $("applyProgramBtn").addEventListener("click",applyProgram);
  $("cancelEditBtn").addEventListener("click",()=>{$("editorArea").classList.add("hidden");$("programEditor").value=state.programLines.join("\n");});
  $("saveProgramBtn").addEventListener("click",()=>{try{localStorage.setItem("wg_krl_program",state.programLines.join("\n"));footer("Программа сохранена на устройстве");addMessage("0000","Программа сохранена локально.","info");}catch(_){addMessage("0002","Не удалось сохранить программу в хранилище.","error");}});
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
    state.mode="T1";state.ov=10;state.estop=false;state.drives=false;state.currentLine=0;state.outputs={1:false,2:false,3:false};state.axes=[0,90,-90,0,0,0];try{localStorage.setItem("wg_axis_values",JSON.stringify(state.axes));}catch(_){}state.frame="JOINT";state.messages=[];
    $("editorArea").classList.add("hidden");setView("program");renderProgram();
    addMessage("0000","Симулятор сброшен к исходным значениям.","info");render();
  });
  $("fullscreenBtn").addEventListener("click",async()=>{
    try{if(!document.fullscreenElement)await document.documentElement.requestFullscreen();else await document.exitFullscreen();}
    catch(_){footer("Полноэкранный режим недоступен на этом устройстве");}
  });
  document.querySelectorAll(".keyboard button,.numeric-cluster button").forEach(b=>b.addEventListener("click",()=>{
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
    const active=localStorage.getItem("wg_active_page");
    if(active&&document.getElementById("page-"+active))setPage(active);
  }catch(_){}
  renderProgram();render();
  renderMessages();
  updateProgress();
  addMessage("0000","Учебная среда запущена. Робот не подключён.","info");
})();