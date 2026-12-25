const {test} = require('node:test');
const assert = require('node:assert/strict');
const {Student, EnrolledStudent} = require('../dist/index.js');

test('calculates an average and displays a failing grade', () => {
  const student = new EnrolledStudent(2, 'Ravi', [30, 48], 'Mathematics');
  assert.equal(student.average(), 39);
  assert.match(student.describe(), /Fail.*Mathematics/);
  assert.equal(new Student(3, 'Noor', []).average(), 0);
});
