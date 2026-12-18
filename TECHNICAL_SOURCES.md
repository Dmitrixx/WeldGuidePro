# Technical source register — WeldGuidePro

This file records the sources used when expanding the KUKA KR C2 / KSS 5.5, WAGO INTERBUS and SKS Q8p reference articles.

## KUKA KR C2 / KSS 5.5

- **KUKA System Software 5.5 END V1 EN — Operating and Programming Instructions.** The copy consulted for this reference work is a third-party hosted copy on Scribd; it is not a current KUKA support portal. Use the original documentation supplied with the controller or obtain the matching manual from KUKA before performing a field operation.
  - Machine data: section 5.2. The manual states that loaded machine data must be checked against the robot rating plate and warns not to move the robot when incorrect machine data are loaded.
  - TOOL / TCP and orientation: section 5.7.1.4 and related tool calibration sections.
  - BASE calibration: section 5.7.3, including the 3-point method.
  - Tool/Base naming and variable overview: chapter 6.
  - Archiving media: the manual distinguishes standard KR C2 (floppy disk or network path) from KR C2 edition2005 (floppy disk, writable USB media and network path). USB/network destinations require configuration in KRC Configurator; for USB the manual specifies the KUKA USB stick.
  - Archiving and restoring: archive selections, Archive All, overwriting an existing archive, and compatibility between KSS archive versions.
  - KCP hot-plug and enabling switch: KCP disconnect sequence and the three-position enabling switch.
  - Reference copy: https://www.scribd.com/document/401621588/KSS-5-5-Operating-and-Programming-Instructions-for-End-Users-pdf

## WAGO 750-334 / INTERBUS

- **WAGO 750-334 Fieldbus Coupler INTERBUS EN 50254, fibre-optic connection.**
  - Official WAGO 750-series documentation index: https://www.wago.com/wagoweb/documentation/navigate/ni0d___e.htm
  - WAGO 750-334 product entry: https://www.wago.com/750-334
  - Archived data-sheet copy consulted for terminal/LED identification: https://static6.arrow.com/aropdfconversion/71fe21463ab2a87adc7d05ec8e502d3cc184bd4f/wago750334en.pdf
  - LED indications must be interpreted against the actual bus topology and exact module variant. The app does not assign a universal normal/fault meaning to RD color; use the matching 750-334 manual and master diagnostics.

## SKS / Q8 family

- SKS official information on software, networking and Q8Tool: https://www.sks-welding.com/en/products/welding-machines/software-/-it
- SKS official information on welding-data recording and process-data archives: https://www.sks-welding.com/en/application/additional-functions/welding-data-recording
- The SKS material describes functions and generations supported by those pages; it does **not** establish that every Q8p controller in every firmware/configuration exposes the same function set.
- P1/P2, G/T, GASPREFLOW, PROG-TIMER, wire-feed and voltage/current examples in this application are retained from the user's supplied project reference for this particular post. They are clearly marked as cell-specific examples and must be checked against the installed Q8p version, actual wire/gas, approved WPS and the integrator's I/O timing.

## User-provided cell reference

- `KUKA_KRC2_Q8P_SETUP_GUIDE.md` from the supplied project archive is the source for the local KRC2 ↔ SKS Q8p signal mapping, project-specific parameter examples, and example KRL/SPS notes.
- This file is not a manufacturer standard, safety validation, or universal wiring diagram. Always verify the installed controller's I/O map, electrical drawings, safety circuits, machine data and process parameters before using the information on hardware.

## Safety and applicability boundary

- Diagrams inside the app are explanatory reference drawings; they are not electrical schematics, safety circuit designs, or approved robot programs.
- Images extracted from the supplied project archive are used as reference illustrations. Captions distinguish manual screenshots, equipment photos and simplified functional diagrams.
- Numeric welding examples are not recommendations for a new WPS. Production parameters must come from the qualified WPS and the actual wire, shielding gas, joint, material, thickness, position and equipment.
- No instruction in this app authorizes bypassing E-STOP, guard interlocks, enabling devices, safety-rated fieldbus or other protective functions.


## Additional verification for safety-critical KUKA diagnostics

- **KUKA KSS 5.5/5.6 System Variables V2 EN, issued 15.09.2011.** The $RED_T1_OV_CP entry describes the choice between percentage reduction via $RED_T1 and reduction to $VEL_CP_T1 for CP motions in T1; it does not identify this variable as a universal remedy for a message named TPA20. The $PRO_ACT entry describes process activity at robot/program level, including program and interrupt processing; it is not a safety-rated signal and must not be presented as an E-STOP/ArcOff substitute.
  - Reference copy: https://studylib.net/doc/27095884/kss-55-56-system-variables-en
- **KUKA System Software — Error Messages / Troubleshooting, issued 10.10.2004, version 01.** Used to check the wording of messages 106 (PERFORM MASTERING), 1355 (DEADMAN SWITCH REQUIRED), 1356 (START KEY REQUIRED), 1350 (BCO REACHED), 1351 (DRIFT COMPENSATION ABORTED), 220 (DRIVES CONTACTOR OFF, INTERMEDIATE CIRCUIT LOADED) and 284 (low accumulator voltage during last buffering). This is an older KSS reference; verify each message against the controller's actual KSS version and full message text.
  - Reference copy: https://www.hgpauction.com/wp-content/uploads/2017/02/KR-C-Error-Messages-Troubleshooting.pdf
  - Additional copy for message 220 and intermediate-circuit discharge warning: https://robot.zaab.org/wp-content/uploads/2014/04/KR-C-Error-Messages-Troubleshooting.pdf
- **KUKA KRC System Messages — message 1058 (SAK travel with START-Plus required).** Used only to distinguish this message from 1356, which is START KEY REQUIRED in the KSS error-message reference. Confirm the exact KSS generation and message text before operating.
  - Reference copy: https://de.scribd.com/document/703187308/KRC-Systemmeldungen
- **KUKA KR C2 edition05 Operating Instructions, version 3.3, issued 11.07.2007.** Use the matching controller/robot documentation for the actual battery and maintenance procedure; battery type, voltage thresholds and replacement method must not be generalized across cabinet variants.
  - Reference copy: https://manuals.plus/m/c2454a53453416960fbe8b3f01e64a3095358fbcf55b855b4d48f3ae35c59416.pdf
- **WAGO 750-334 Fieldbus Coupler INTERBUS, fibre-optic connection.** WAGO's product/documentation index identifies the 750-334 as an INTERBUS fibre-optic coupler. The archived data sheet lists the front-panel LED names and colors, but does not establish that a particular RD color means a normal final-ring-node state. Diagnose LED behavior using the specific 750-334 manual, ring topology and master diagnostics.
  - WAGO documentation index: https://www.wago.com/wagoweb/documentation/navigate/ni0d___e.htm
  - Product entry: https://www.wago.com/750-334
  - Data sheet copy: https://static6.arrow.com/aropdfconversion/71fe21463ab2a87adc7d05ec8e502d3cc184bd4f/wago750334en.pdf

