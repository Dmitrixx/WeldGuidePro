const assert = require('node:assert/strict');
const profile = require('../robot-profiles.js').classicKR16;
const kinematics = require('../robot-kinematics.js');

function angleError(a, b) {
  return Math.abs(kinematics.wrapDeg(a - b));
}

const axisRanges = profile.axisRanges;
for (const [name, waypoint] of Object.entries(profile.waypoints)) {
  assert.equal(waypoint.axes.length, 6, `${name} must have six joint values`);
  assert.equal(waypoint.cart.length, 6, `${name} must have six Cartesian values`);
  waypoint.axes.forEach((axis, i) => {
    assert.ok(axis >= axisRanges[i][0] && axis <= axisRanges[i][1],
      `${name} axis A${i + 1} = ${axis} is outside the reference range`);
  });
  const forward = kinematics.forward(waypoint.axes);
  const pose = forward.pose;
  assert.deepEqual(forward.jointPositionsScene.tcp, forward.scenePosition,
    `${name} preview TCP and FK scene position must be identical`);
  for (const joint of ['base', 'shoulder', 'elbow', 'wrist4', 'wrist5', 'wrist6', 'tcp']) {
    assert.equal(forward.jointPositionsScene[joint].length, 3,
      `${name} joint ${joint} must expose XYZ`);
    assert.ok(forward.jointPositionsScene[joint].every(Number.isFinite),
      `${name} joint ${joint} coordinates must be finite`);
  }
  for (let i = 0; i < 3; i++) {
    assert.ok(Math.abs(pose[i] - waypoint.cart[i]) <= 3,
      `${name} TCP XYZ mismatch at ${i}: FK=${pose[i]}, taught=${waypoint.cart[i]} mm`);
  }
  for (let i = 3; i < 6; i++) {
    assert.ok(angleError(pose[i], waypoint.cart[i]) <= 2,
      `${name} TCP ABC mismatch at ${i}: FK=${pose[i]}, taught=${waypoint.cart[i]} deg`);
  }
}

// TOOL-frame translation must follow the current TCP orientation; BASE/WORLD are base-aligned in this training profile.
const p1Forward = kinematics.forward(profile.waypoints.P1.axes);
const start = p1Forward.pose;
const toolXStep = kinematics.cartesianStep(start, 1, 5, 'TOOL');
assert.ok(toolXStep, 'TOOL-frame Cartesian step should produce a target pose');
for (let i = 0; i < 3; i++) {
  assert.ok(Math.abs((toolXStep[i] - start[i]) - p1Forward.kukaMatrix[i] * 5) < 1e-5,
    `TOOL X translation must follow the TCP X axis at component ${i}`);
}
const baseXStep = kinematics.cartesianStep(start, 1, 5, 'BASE');
assert.equal(baseXStep[0], start[0] + 5);
assert.equal(baseXStep[1], start[1]);
assert.equal(baseXStep[2], start[2]);
const toolRotationStep = kinematics.cartesianStep(start, 4, 5, 'TOOL');
assert.ok(toolRotationStep, 'TOOL-frame rotation should produce a target pose');
assert.deepEqual(toolRotationStep.slice(0, 3), start.slice(0, 3), 'rotation about TCP must keep its position fixed');
assert.ok(toolRotationStep.slice(3).some((angle, i) => angleError(angle, start[i + 3]) > 0.1),
  'TOOL-frame rotation should change the TCP orientation');

// Gimbal lock makes Euler A/C non-unique; the module should choose a finite equivalent representation.
const singularPose = [100, 200, 300, 45, 90, 30];
const singularStep = kinematics.cartesianStep(singularPose, 4, 1, 'BASE');
assert.ok(singularStep && singularStep.every(Number.isFinite),
  'Cartesian jog near B=90 degrees must not generate NaN/Infinity');
assert.deepEqual(singularStep.slice(0, 3), singularPose.slice(0, 3),
  'orientation jog near a singularity must preserve TCP position');

// A small Cartesian move should be solved in joint space and preserve the TCP orientation.
const target = start.slice();
target[0] += 1.5;
target[1] -= 1.0;
const solved = kinematics.inverse(target, profile.waypoints.P1.axes);
assert.ok(Array.isArray(solved) && solved.length === 6, 'nearby Cartesian jog target must have an IK solution');
solved.forEach((axis, i) => {
  assert.ok(Number.isFinite(axis), `IK axis A${i + 1} must be finite`);
  assert.ok(axis >= axisRanges[i][0] && axis <= axisRanges[i][1], `IK axis A${i + 1} must stay in range`);
});
const reached = kinematics.forward(solved).pose;
assert.ok(Math.hypot(reached[0] - target[0], reached[1] - target[1], reached[2] - target[2]) <= 1.6,
  'IK should reach a nearby position target within 1.6 mm');
for (let i = 3; i < 6; i++) assert.ok(angleError(reached[i], target[i]) <= 1.5,
  `IK should preserve TCP orientation component ${i - 3}`);

assert.equal(kinematics.inverse([10000, 10000, 10000, 0, 0, 0], profile.homeAxes), null,
  'IK should reject a clearly unreachable target');
console.log('Kinematics tests passed: teaching points, XYZABC FK consistency, local IK, limits, unreachable target.');
