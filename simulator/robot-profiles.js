/* Shared robot reference data for the offline training simulator.
 * This profile describes the classic KR 16 for KR C2; it is not a generic KUKA model
 * and is not safety-rated machine data.
 */
(function(root) {
  'use strict';

  const profiles = {
    classicKR16: {
      id: 'classic-kr16-krc2',
      dataVersion: 2,
      displayName: 'KUKA KR 16 (classic / KR C2)',
      controller: 'KR C2',
      ratedPayloadKg: 16,
      nominalReachMm: 1611,
      axisRanges: [
        [-185, 185],
        [-155, 35],
        [-130, 154],
        [-350, 350],
        [-130, 130],
        [-350, 350]
      ],
      // Maximum rated-payload speeds from the same technical sheet (deg/s).
      // These are reference maxima; the educational animation does not emulate controller dynamics.
      axisSpeedsDegPerSecond: [156, 156, 156, 330, 330, 615],
      // Joint offsets below define the stylized training geometry, NOT manufacturer CAD dimensions.
      visualGeometry: {
        shoulderHeightM: 0.61,
        upperArmLengthM: 0.61,
        forearmLengthM: 0.53,
        wrist4OffsetM: 0.12,
        wrist5OffsetM: 0.30,
        flangeOffsetM: 0.14,
        torchLengthM: 0.43,
        torchRotationZDeg: -90
      },
      // Teaching poses were checked against the scene FK so TCP stays above the floor and near the virtual fixture.
      // HOME/P1/P2 are illustrations, not real factory positions or a collision-free path.
      homeAxes: [3, -69.7, 148.9, 6.1, -80.4, 0],
      waypoints: {
        HOME: { axes: [3, -69.7, 148.9, 6.1, -80.4, 0], cart: [1192, 154, 659, 144, 88.4, 135] },
        P1:   { axes: [-6, 17.4, 0, 0, -85.6, 0], cart: [1517, -160, 179, 174, 21.8, -180] },
        P2:   { axes: [-21.4, 14.7, 1, -1.1, -77, 0], cart: [1515, -611, 178, 158.9, 28.7, -178.8] }
      },
      sources: {
        datasheet: 'https://www.kuka.com/-/media/kuka-downloads/imported/8350ff3ca11642998dbdc81dcc2ed44c/db_kr_16_en.pdf',
        controllerManual: 'https://rgbelektronika.eu/wp-content/uploads/2024/06/Kuka_KR_C2_manual.pdf'
      }
    }
  };

  if (root) root.WeldGuideRobotProfiles = profiles;
  if (typeof module !== 'undefined' && module.exports) module.exports = profiles;
})(typeof window !== 'undefined' ? window : null);
