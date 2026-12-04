import assert from 'node:assert/strict';
import { spawnSync } from 'node:child_process';
import {
  mkdirSync,
  mkdtempSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import test from 'node:test';
import { fileURLToPath } from 'node:url';

const verifier = fileURLToPath(
  new URL('./verify-catalog-release.sh', import.meta.url),
);
const diagnostic =
  'Production catalog source is not configured; sample catalog cannot be released';
test('release verifier accepts only an intended catalog rejection', () => {
  for (const [message, exitCode, accepted] of [
    [diagnostic, 1, true],
    [diagnostic, 0, false],
    ['Signing or SDK unavailable', 1, false],
    ['', 0, false],
  ]) {
    const result = spawnSync(
      '/bin/bash',
      [
        verifier,
        process.execPath,
        '-e',
        `console.log(${JSON.stringify(message)}); process.exit(${exitCode})`,
      ],
      { encoding: 'utf8' },
    );
    assert.equal(result.status === 0, accepted, result.stdout + result.stderr);
  }
});

test('Xcode script rejects archives in every configuration and permits Debug builds', () => {
  const project = readFileSync(
    new URL('../iosApp/project.yml', import.meta.url),
    'utf8',
  );
  const script = project
    .match(
      /        script: \|\n([\s\S]*?)        basedOnDependencyAnalysis:/,
    )[1]
    .replace(/^          /gm, '');
  const root = mkdtempSync(join(tmpdir(), 'catalog-xcode-'));
  try {
    mkdirSync(join(root, 'iosApp'));
    writeFileSync(join(root, 'gradlew'), '#!/bin/sh\necho framework-build\n', {
      mode: 0o755,
    });
    for (const [action, configuration, accepted] of [
      ['build', 'Debug', true],
      ['install', 'Debug', false],
      ['build', 'Release', false],
      ['install', 'Release', false],
    ]) {
      const result = spawnSync('/bin/bash', ['-c', script], {
        encoding: 'utf8',
        env: {
          ...process.env,
          ACTION: action,
          CONFIGURATION: configuration,
          SRCROOT: join(root, 'iosApp'),
        },
      });
      if (accepted)
        assert.equal(result.status, 0, result.stdout + result.stderr);
      else {
        assert.notEqual(result.status, 0);
        assert.match(
          result.stdout + result.stderr,
          /Production catalog source is not configured/,
        );
        assert.doesNotMatch(result.stdout + result.stderr, /framework-build/);
      }
    }
  } finally {
    rmSync(root, { recursive: true });
  }
});

test('Xcode analytics script rejects release archives without PostHog token', () => {
  const project = readFileSync(
    new URL('../iosApp/project.yml', import.meta.url),
    'utf8',
  );
  const script = project
    .match(
      /- name: Verify release analytics configuration\n        script: \|\n([\s\S]*?)        basedOnDependencyAnalysis:/,
    )[1]
    .replace(/^          /gm, '');
  for (const [action, configuration, token, accepted] of [
    ['build', 'Debug', '', true],
    ['install', 'Debug', '', false],
    ['build', 'Release', '', false],
    ['install', 'Release', '', false],
    ['build', 'Release', 'phc_test_token', true],
    ['install', 'Release', 'phc_test_token', true],
  ]) {
    const result = spawnSync('/bin/bash', ['-c', script], {
      encoding: 'utf8',
      env: {
        ...process.env,
        ACTION: action,
        CONFIGURATION: configuration,
        SINGBRIDGE_POSTHOG_IOS_PROJECT_TOKEN: token,
      },
    });
    if (accepted) {
      assert.equal(result.status, 0, result.stdout + result.stderr);
    } else {
      assert.notEqual(result.status, 0);
      assert.match(
        result.stdout + result.stderr,
        /Production PostHog configuration is missing/,
      );
    }
  }
});
