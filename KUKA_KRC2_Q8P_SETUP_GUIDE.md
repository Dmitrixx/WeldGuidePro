# Памятка по настройке KUKA KR C2 (KR2210) + WAGO 750-334 + SKS Q8p

## 1. Питание и стабилизатор
- Допуск: `3×400 В −10% … 415 В +10%` (`~360–456 В`), `49–61 Гц`.
- Мощность KR C2: до `13,5 кВА` → при нестабильной сети нужен стабилизатор от `15–20 кВА` (электронный/инверторный, с учётом рекуперации; не релейный).
- `N` на `X1` нужен только для сервисной розетки 230 В.
- Буферные АКБ: `2×12 В` (`24 В`); при разряде — ошибка `284` и сброс юстировки.

## 2. Шина INTERBUS — WAGO 750-334 (оптоволокно)
- Норма светодиодов: `READY`, `BA`, `RC`, `I/O RUN` — **зелёные**, `I/O ERR` — выключен, `RD` — красный (норма для последнего узла кольца).
- Если `BA` и `RC` погасли при вставленном кабеле: `конфиг → 1 вводы/выводы драйвер → 1 Сброс -драйвера → 2 I/O реконфигурировать` (или `сбросить` / `реконфиг` в `Конфигурация драйвера-вх/вых.`).
- В `Ibus.log`: плата `InterBus (PCI)`, `FW 4.63`, `HW 22`, `500k Baud`, модули `0x100`, `0x200–0x204`, конец `LAST_ENTRY`.

## 3. Карта E/A (KRC2 ↔ SKS Q8p)
- **Вводы (`Tab +`):** `25` `welding ready`, `26` `release`, `27` `allarm`, `28` `kontakt`.
- **Выводы:** `9` `spray`, `10` `clean torch`, `11/12` `torch lock/unlock`, `13/14` `clean up/down`, `17–21` `teil 1..16`, `22–23` `group 1..2`, `25` `welding on`, `26` `gas test`, `27/28` `feed fwd/rev`, `29/30` `p 1/p 2`.
- Ручное переключение выходов — **только в `T1`** и при удержании кнопки согласия.

## 4. SKS / Leipold MULTIPROCESS-Q8p
- Рабочий экран: `MIG/MAGm Extern`, `G 00 T 01`, `P1 - BREAK -`.
- Вход в параметры: `PAR` (`EDITMODE`), выход: `LCD`.
- Сверять: `SHIELDGAS` (`100%CO2` vs `Corgon18`), `WIRE-DIMENSION` (`0.8 mm` vs `1.2 mm`).
- **P1:** `GASPREFLOW 0.20s`, `PROG-TIMER 0.2s` (итого `0.40s`!), `WIREFEED1`: `5.0–7.0 m/min` (снизить с `20.0`).
- **P2:** `WIREFEED1`: `4.5–6.5 m/min` (0.8 мм) / `5.0–8.0 m/min` (1.0–1.2 мм); ориентир из практики `V_WELD 1.20 m/min` (`0.02 m/s`), `Uweld 17.4V` (`−2.4V`), `152A`.

## 5. WELD.SRC, скорости и защита от прожога
- Вставка `OUT`: верхнее меню **`команды → 3 логика → OUT`**.
- Убирать **`CONT`** с `P2`, `P3` и обеих команд `OUT 25`.
- В `T1` на сухом тесте: `POV 10–30%`. При пробной сварке в `T1`: **`POV 100%`**.
- Скорость `LIN P3`: `1,5–2 мм` → `0.008–0.012 м/с`; `3–5 мм` → `0.006–0.009 м/с`; `6–10 мм` → `0.004–0.006 м/с`.
- Защита от прожога (если робот встал на полшва): `ArcOff` (`ArcTech`) или автосброс в `SPS.SUB`:
```krl
IF NOT $PRO_ACT THEN
  $OUT[25] = FALSE
ENDIF
```

## 6. Коды ошибок KR C2
- **`TPA20`:** изменить `BOOL $RED_T1_OV_CP=FALSE` в `KRC:\\STEU\\MADA\\$CUSTOM.DAT` (Эксперт `kuka`, отменить программу, **Открыть**).
- **`Justage` («Режим пуска активен»):** закрыть окна (`ESC`), холодный старт (`конфиг → 8 → 0`, затем главный выключатель `OFF`/`ON`).
- **`106`:** юстировка через `пр. устан → 1 юстировка → 0 часы` от `+` к `−` (переюстировка — сначала `2 деюстировать`).
- **`220 | KS`:** разряд конденсаторов звена пост. тока (5–10 с, `все квит`).
- **`284`:** разряд АКБ 24 В.
- **`1350`:** `SAK достигнут`.
- **`1355`:** удерживать кнопку согласия в среднем положении.
- **`1356 / 1058`:** нажать и держать зелёную `+` для выхода на `HOME`.
- **`1376`:** приводы выключены / блокировка выше по журналу.
- **`1421`:** ошибка анализа в старой пользовательской программе.

## 7. Сводка режимов и примеров программ сварки (KRL + SKS Q8p)

| Вид шва / задача | Проволока | Скорость `LIN` (`POV 100%`) | Подача `WIREFEED1` (`P2`) | Особенности |
| :--- | :--- | :--- | :--- | :--- |
| Стыковой 1,5–2 мм (`PA`) | 0.8 мм | `0.008–0.012 м/с` | `4.5–6.0 m/min` | ~95–130 A, без `CONT` |
| Стыковой 3–5 мм (`PA`) | 0.8–1.0 мм | `0.006–0.009 м/с` | `6.0–8.5 m/min` | ~140–190 A |
| Стыковой 6–10 мм (`PA`) | 1.2 мм | `0.004–0.006 м/с` | `7.0–10.0 m/min` | ~200–260 A, лучше 2–3 прохода |
| Угловой катет 3 мм (`PB`) | 0.8 мм | `0.009–0.012 м/с` | `5.5–7.5 m/min` | Угол 45° / 10–15°, отход под 45° |
| Угловой катет 4–5 мм (`PB`) | 1.0–1.2 мм | `0.007–0.009 м/с` | `7.0–9.0 m/min` | ~170–220 A |
| Нахлёст / тонкий 1–1,2 мм | 0.8 мм | `0.012–0.016 м/с` | `3.5–4.8 m/min` | `Uweld −2.0…−3.0 V`, лучше `Corgon18` |
| Прихватки (`WELD_TACK`) | 0.8–1.2 мм | точка | P1: `5–7 m/min` | `WAIT 0.8–1.2 sec` (учёт `0.40s` Q8p!) |
| Круговой (`CIRC`) | 0.8–1.2 мм | `0.006–0.010 м/с` | по толщине | 2 полудуги + перекрытие `5–10 мм` |

### Пример `WELD_BUTT.SRC` (с выбором `G00 T01`)
```krl
INI
PTP HOME Vel= 50 % DEFAULT
OUT 22 'group 1' State= FALSE
OUT 23 'group 2' State= FALSE
OUT 17 'teil 1' State= TRUE
OUT 29 'p 1' State= TRUE
PTP P1 Vel= 35 % PDAT1 Tool[1]:torch Base[0]
LIN P2 Vel= 0.1 m/s CPDAT1 Tool[1]:torch Base[0]
OUT 25 'welding on' State= TRUE
WAIT Time= 0.5 sec
LIN P3 Vel= 0.008 m/s CPDAT2 Tool[1]:torch Base[0]
OUT 25 'welding on' State= FALSE
WAIT Time= 0.5 sec
LIN P4 Vel= 0.2 m/s CPDAT3 Tool[1]:torch Base[0]
PTP HOME Vel= 50 % DEFAULT
```

### Пример `WELD_CIRC.SRC` (круг 2 полудугами)
```krl
PTP P1 Vel= 35 % PDAT1 Tool[1]:torch Base[0]
LIN P2 Vel= 0.1 m/s CPDAT1 Tool[1]:torch Base[0]
OUT 25 'welding on' State= TRUE
WAIT Time= 0.45 sec
CIRC P3, P4 Vel= 0.008 m/s CPDAT2 Tool[1]:torch Base[0]
CIRC P5, P6 Vel= 0.008 m/s CPDAT3 Tool[1]:torch Base[0]
OUT 25 'welding on' State= FALSE
WAIT Time= 0.4 sec
LIN P7 Vel= 0.2 m/s CPDAT4 Tool[1]:torch Base[0]
PTP HOME Vel= 50 % DEFAULT
```

### Пример `TORCH_CLEAN.SRC` (станция очистки `OUT 9, 10`)
```krl
PTP P_CLEAN_UP Vel= 35 % PDAT1 Tool[1]:torch Base[0]
LIN P_CLEAN_IN Vel= 0.1 m/s CPDAT1 Tool[1]:torch Base[0]
OUT 10 'clean torch' State= TRUE
WAIT Time= 2.0 sec
OUT 10 'clean torch' State= FALSE
LIN P_CLEAN_UP Vel= 0.15 m/s CPDAT2 Tool[1]:torch Base[0]
PTP P_SPRAY Vel= 30 % PDAT2 Tool[1]:torch Base[0]
OUT 9 'spray' State= TRUE
WAIT Time= 0.5 sec
OUT 9 'spray' State= FALSE
WAIT Time= 0.3 sec
PTP HOME Vel= 50 % DEFAULT
```

### Двоичный выбор `T` на `SKS Q8p` (`OUT 17–21`)
- `T01` = `OUT 17`
- `T02` = `OUT 18`
- `T03` = `OUT 17 + 18`
- `T04` = `OUT 19`
- `T05` = `OUT 17 + 19`
- Группа `G`: `OUT 22` (`group 1`), `OUT 23` (`group 2`)
