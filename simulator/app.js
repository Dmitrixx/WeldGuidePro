(() => {
  const $ = (id) => document.getElementById(id);
  const state = {
    mode: "T1", ov: 10, estop: false, drives: false, running: false,
    stepMode: false, activeAxis: null, frame: "JOINT", view: "program",
    coordMode: "axis", currentLine: 0, messages: [], outputs: {1:false,2:false,3:false},
    axes: [0,-90,90,0,0,0], timers: [], runToken: 0
  };
  const programLines = [
    "DEF TRAINER_TEST()",
    "  BAS(#INITMOV, 0)",
    "  $OUT[1] = TRUE",
    "  WAIT SEC 1",
    "  $OUT[1] = FALSE",
    "  PTP P1",
    "END"
  ];
  const clamp = (n,min,max) => Math.max(min,Math.min(max,n));
  function addMessage(code,text,type="info") {
    state.messages.unshift({code,text,type,time:new Date().toLocaleTimeString([], {hour:"2-digit",minute:"2-digit",second:"2-digit"})});
    state.messages = state.messages.slice(0,8);
    renderMessages();
    $("messageCount").textContent = state.messages.length;
    footer(text);
  }
  function footer(text) { $("footerMessage").textContent = text; }
  function blockMovement(message) {
    addMessage("1376", message, "error");
    footer("Движение заблокировано");
  }
  function renderMessages() {
    const list = $("messageList");
    if (!state.messages.length) { list.innerHTML = '<div class="message info">Нет активных сообщений</div>'; return; }
    list.innerHTML = state.messages.map(m => '<div class="message '+m.type+'"><b>'+escapeHtml(m.code)+': '+escapeHtml(m.text)+'</b><small>'+m.time+'</small></div>').join("");
  }
  function escapeHtml(s) { return String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])); }
  function setView(view) {
    state.view = view;
    document.querySelectorAll(".hmi-tab").forEach(b=>b.classList.toggle("active",b.dataset.view===view));
    document.querySelectorAll(".view").forEach(v=>v.classList.toggle("active",v.id==="view-"+view));
  }
  function render() {
    $("modeStatus").textContent=state.mode;
    $("sideMode").textContent=state.mode;
    $("ovLabel").textContent=state.ov+"%";
    $("sideOv").textContent=state.ov+"%";
    $("sliderValue").textContent=state.ov+"%";
    $("driveIndicator").textContent=state.drives?"I":"O";
    $("driveIndicator").classList.toggle("on",state.drives);
    $("driveIndicator").classList.toggle("off",!state.drives);
    $("sideDrives").textContent=state.drives?"Вкл.":"Выкл.";
    $("runStatus").textContent=state.running?"RUN":"STOP";
    $("runStatus").classList.toggle("run",state.running);
    $("runStatus").classList.toggle("stop",!state.running);
    $("sideAxis").textContent=state.activeAxis ? "A"+state.activeAxis : "—";
    $("sideAxis").style.color=state.activeAxis?"var(--orange)":"";
    $("stateText").textContent=state.estop?"Аварийный стоп активен":state.running?"Выполняется тестовая программа":state.drives?"Приводы виртуально включены":"Готов к обучению";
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
    document.querySelectorAll("#programCode .line").forEach((el,i)=>el.classList.toggle("current",i===state.currentLine));
    renderOutputs();
  }
  function renderOutputs() {
    $("ioList").innerHTML=Object.entries(state.outputs).map(([n,on])=>'<div class="io-row"><span><i class="io-light '+(on?'on':'')+'"></i>$OUT['+n+']</span><b>'+(on?'TRUE':'FALSE')+'</b></div>').join("");
  }
  function setMode(mode) {
    state.mode=mode;
    if(mode==="AUT"||mode==="AUT EXT") { state.drives=false; stopJog(); }
    addMessage("0000","Режим установлен: "+mode,"info");
    render();
  }
  function stopJog() {
    state.activeAxis=null;
    document.querySelectorAll(".jog.pressed").forEach(b=>b.classList.remove("pressed"));
    render();
  }
  function startJog(axis,dir,button) {
    if(state.estop){blockMovement("Аварийный стоп активен. Сбрось E-STOP в симуляторе.");return;}
    if(state.mode!=="T1"&&state.mode!=="T2"){blockMovement("Ручное перемещение недоступно в режиме "+state.mode+".");return;}
    if(!state.drives){blockMovement("Виртуальные приводы выключены. Удерживай подтверждение deadman на стенде нельзя эмулировать полностью; нажми RESET для учебного включения приводов.");return;}
    stopJog();
    state.activeAxis=axis;
    button.classList.add("pressed");
    const tick=()=>{
      if(state.activeAxis!==axis || state.estop || !state.drives) return;
      const rate=(state.ov/100)*1.5;
      state.axes[axis-1]=clamp(state.axes[axis-1]+dir*rate,-180,180);
      render();
    };
    tick();
    const id=setInterval(tick,80);
    state.timers.push(id);
    button._jogTimer=id;
    render();
  }
  function endJog(button) {
    if(button._jogTimer){clearInterval(button._jogTimer);state.timers=state.timers.filter(t=>t!==button._jogTimer);button._jogTimer=null;}
    stopJog();
  }
  function emergencyStop() {
    state.estop=!state.estop;
    if(state.estop){
      state.drives=false; stopProgram(); stopJog();
      addMessage("1025","Emergency stop pressed","error");
    } else {
      addMessage("0000","Аварийный стоп сброшен в симуляторе. Проверь состояние перед продолжением.","info");
    }
    render();
  }
  function stopProgram() {
    state.runToken++;
    state.running=false;
    state.timers.forEach(clearTimeout);state.timers=[];
    render();
  }
  function reset() {
    stopProgram(); stopJog();
    state.drives=!state.estop;
    if(state.estop) addMessage("1025","Сначала сбрось E-STOP.","error");
    else addMessage("0000","Виртуальные приводы включены; аппаратная готовность не моделируется.","info");
    render();
  }
  async function runProgram(singleStep=false) {
    if(state.estop){blockMovement("Запуск заблокирован: активен E-STOP.");return;}
    if(state.mode!=="AUT"&&state.mode!=="AUT EXT"){blockMovement("Для запуска тестовой программы выбери AUT или AUT EXT.");return;}
    if(state.running&&!singleStep){return;}
    if(!singleStep) { state.running=true; state.currentLine=0; render(); }
    const token=++state.runToken;
    const executeLine=async(index)=>{
      if(token!==state.runToken||state.estop)return;
      if(index>=programLines.length){state.running=false;state.currentLine=0;addMessage("0000","Тестовая программа завершена.","info");render();return;}
      state.currentLine=index;
      const line=programLines[index];
      const out=line.match(/\$OUT\[(\d+)\]\s*=\s*(TRUE|FALSE)/i);
      if(out) state.outputs[Number(out[1])]=out[2].toUpperCase()==="TRUE";
      render();
      if(/WAIT\s+SEC/i.test(line)){
        const seconds=Number((line.match(/WAIT\s+SEC\s+([\d.]+)/i)||[])[1]||1);
        await new Promise(resolve=>{const t=setTimeout(resolve,clamp(seconds,0,5)*1000);state.timers.push(t);});
      } else if(/^\s*PTP\s+P1/i.test(line)){
        // Deliberately illustrative interpolation, not real robot kinematics.
        const target=[20,-65,75,0,20,0];
        for(let n=1;n<=20;n++){
          if(token!==state.runToken||state.estop)return;
          state.axes=state.axes.map((v,i)=>v+(target[i]-v)/ (21-n));
          render();
          await new Promise(resolve=>{const t=setTimeout(resolve,45);state.timers.push(t);});
        }
      } else {
        await new Promise(resolve=>{const t=setTimeout(resolve,250);state.timers.push(t);});
      }
      if(singleStep){state.running=false;render();return;}
      executeLine(index+1);
    };
    executeLine(state.currentLine);
  }
  document.querySelectorAll(".hmi-tab").forEach(b=>b.addEventListener("click",()=>setView(b.dataset.view)));
  $("axisMode").addEventListener("click",()=>{state.coordMode="axis";$("axisMode").classList.add("selected");$("cartMode").classList.remove("selected");$("axisCoords").classList.remove("hidden");$("cartCoords").classList.add("hidden");});
  $("cartMode").addEventListener("click",()=>{state.coordMode="cart";$("cartMode").classList.add("selected");$("axisMode").classList.remove("selected");$("cartCoords").classList.remove("hidden");$("axisCoords").classList.add("hidden");});
  $("modeSelect").addEventListener("change",e=>setMode(e.target.value));
  $("ovSlider").addEventListener("input",e=>{state.ov=Number(e.target.value);render();});
  document.querySelectorAll(".frame").forEach(b=>b.addEventListener("click",()=>{state.frame=b.dataset.frame;render();}));
  document.querySelectorAll(".jog").forEach(b=>{
    const down=e=>{e.preventDefault();startJog(Number(b.dataset.axis),Number(b.dataset.dir),b);};
    const up=e=>{e.preventDefault();endJog(b);};
    b.addEventListener("pointerdown",down);b.addEventListener("pointerup",up);b.addEventListener("pointerleave",up);b.addEventListener("pointercancel",up);
    b.addEventListener("contextmenu",e=>e.preventDefault());
  });
  $("estopBtn").addEventListener("click",emergencyStop);
  $("resetBtn").addEventListener("click",reset);
  $("stopBtn").addEventListener("click",()=>{stopProgram();stopJog();addMessage("0000","Программа остановлена кнопкой STOP.","info");});
  $("startBtn").addEventListener("click",()=>runProgram(false));
  $("stepBtn").addEventListener("click",()=>{if(!state.running)runProgram(true);});
  $("ackBtn").addEventListener("click",()=>{state.messages=[];renderMessages();$("messageCount").textContent="0";footer("Сообщения подтверждены в симуляторе");});
  $("resetSimBtn").addEventListener("click",()=>{
    stopProgram();stopJog();state.mode="T1";state.ov=10;state.estop=false;state.drives=false;state.currentLine=0;state.outputs={1:false,2:false,3:false};state.axes=[0,-90,90,0,0,0];state.frame="JOINT";state.messages=[];
    addMessage("0000","Симулятор сброшен.","info");render();
  });
  $("fullscreenBtn").addEventListener("click",async()=>{try{if(!document.fullscreenElement)await document.documentElement.requestFullscreen();else await document.exitFullscreen();}catch(e){footer("Полноэкранный режим недоступен в этом браузере");}});
  document.querySelectorAll(".softkeys button").forEach((b,i)=>b.addEventListener("click",()=>{const views=["program","position","io","messages"];setView(views[i%views.length]);footer("Открыт раздел: "+b.textContent);}));
  window.addEventListener("pointerup",()=>{document.querySelectorAll(".jog").forEach(b=>{if(b._jogTimer)endJog(b);});});
  addMessage("0000","Учебный симулятор запущен. Реальное оборудование не подключено.","info");
  render();
})();