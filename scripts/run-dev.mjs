import { spawn, spawnSync } from 'node:child_process';
import { existsSync } from 'node:fs';
import { setTimeout as delay } from 'node:timers/promises';

const isWindows = process.platform === 'win32';
const npmCommand = isWindows ? 'npm.cmd' : 'npm';
const mavenCommand = isWindows ? 'mvn.cmd' : 'mvn';

function checkCommand(command, args, label) {
  const result = spawnSync(command, args, {
    stdio: 'ignore',
    shell: isWindows,
    windowsHide: true
  });

  if (result.error || result.status !== 0) {
    throw new Error(`${label} is required and must be available on PATH.`);
  }
}

function commandResult(command, args) {
  return spawnSync(command, args, {
    encoding: 'utf8',
    windowsHide: true
  });
}

function listeningPids(port) {
  if (isWindows) {
    const ps = `$ErrorActionPreference = 'SilentlyContinue'; ` +
      `Get-NetTCPConnection -State Listen -LocalPort ${port} | ` +
      'Select-Object -ExpandProperty OwningProcess -Unique';
    const result = commandResult('powershell.exe', [
      '-NoProfile', '-NonInteractive', '-Command', ps
    ]);
    if (result.error || result.status !== 0) {
      throw new Error(`Could not inspect port ${port} with PowerShell.`);
    }
    return [...new Set((result.stdout ?? '').match(/\d+/g) ?? [])].map(Number);
  }

  const lsof = commandResult('lsof', [
    '-nP', `-iTCP:${port}`, '-sTCP:LISTEN', '-t'
  ]);
  if (!lsof.error) {
    if (lsof.status === 0) {
      return [...new Set((lsof.stdout ?? '').match(/\d+/g) ?? [])].map(Number);
    }
    if (lsof.status === 1) return [];
    throw new Error(`Could not inspect port ${port} with lsof.`);
  }

  // Linux installations may not include lsof but commonly provide fuser.
  const fuser = commandResult('fuser', ['-n', 'tcp', String(port)]);
  if (fuser.error || fuser.status > 1) {
    throw new Error(`Could not inspect port ${port}; install lsof (or fuser on Linux).`);
  }
  const output = `${fuser.stdout ?? ''} ${fuser.stderr ?? ''}`;
  const pidText = output.match(/:\s*([\d\s]+)/)?.[1] ?? '';
  return [...new Set(pidText.match(/\d+/g) ?? [])].map(Number);
}

function signalPid(pid, signal) {
  try {
    process.kill(pid, signal);
  } catch (error) {
    if (error.code !== 'ESRCH') throw error;
  }
}

async function clearPort(port) {
  const pids = listeningPids(port).filter(pid => pid > 0 && pid !== process.pid);
  if (pids.length === 0) {
    console.log(`Port ${port} is free.`);
    return;
  }

  console.log(`Stopping process(es) ${pids.join(', ')} using port ${port}...`);
  if (isWindows) {
    for (const pid of pids) {
      commandResult('taskkill.exe', ['/PID', String(pid), '/T', '/F']);
    }
  } else {
    for (const pid of pids) signalPid(pid, 'SIGTERM');
    await delay(700);
    for (const pid of listeningPids(port)) signalPid(pid, 'SIGKILL');
  }

  for (let attempt = 0; attempt < 20; attempt++) {
    if (listeningPids(port).length === 0) return;
    await delay(100);
  }
  throw new Error(`Port ${port} is still in use after stopping its listener.`);
}

function runCommand(command, args) {
  return new Promise((resolve, reject) => {
    const child = spawn(command, args, {
      stdio: 'inherit',
      shell: isWindows,
      windowsHide: true
    });
    child.once('error', reject);
    child.once('exit', code => resolve(code ?? 1));
  });
}

function terminateChild(child, signal) {
  if (!child.pid) return;
  if (isWindows) {
    commandResult('taskkill.exe', ['/PID', String(child.pid), '/T', '/F']);
    return;
  }
  try {
    process.kill(-child.pid, signal);
  } catch (error) {
    if (error.code !== 'ESRCH') console.error(`Could not stop process ${child.pid}:`, error.message);
  }
}

async function runServices() {
  const services = [
    { name: 'server', command: mavenCommand, args: ['-f', 'server/pom.xml', 'spring-boot:run'] },
    { name: 'client', command: npmCommand, args: ['--prefix', 'client', 'start'] }
  ];
  const children = services.map(service => ({
    ...service,
    child: spawn(service.command, service.args, {
      stdio: 'inherit',
      shell: isWindows,
      detached: !isWindows,
      windowsHide: true
    })
  }));

  return new Promise(resolve => {
    let stopping = false;

    const stopAll = async (exitCode, signal = 'SIGTERM') => {
      if (stopping) return;
      stopping = true;
      process.off('SIGINT', onInterrupt);
      process.off('SIGTERM', onTerminate);
      console.log('\nStopping Labyrinth of Alexandria...');
      for (const service of children) terminateChild(service.child, signal);
      await delay(isWindows ? 300 : 1200);
      if (!isWindows) {
        for (const service of children) terminateChild(service.child, 'SIGKILL');
      }
      resolve(exitCode);
    };

    const onInterrupt = () => { void stopAll(130, 'SIGTERM'); };
    const onTerminate = () => { void stopAll(143, 'SIGTERM'); };
    process.once('SIGINT', onInterrupt);
    process.once('SIGTERM', onTerminate);

    for (const service of children) {
      service.child.once('error', error => {
        console.error(`Could not start ${service.name}:`, error.message);
        void stopAll(1);
      });
      service.child.once('exit', code => {
        if (!stopping) {
          console.log(`${service.name} stopped.`);
          void stopAll(code ?? 1);
        }
      });
    }
  });
}

async function main() {
  checkCommand(npmCommand, ['--version'], 'Node.js and npm');
  checkCommand(mavenCommand, ['-v'], 'Maven');

  if (!existsSync('client/node_modules')) {
    const installCode = await runCommand(npmCommand, ['--prefix', 'client', 'ci']);
    if (installCode !== 0) process.exitCode = installCode;
    if (installCode !== 0) return;
  }

  await clearPort(4200);
  await clearPort(8080);
  process.exitCode = await runServices();
}

main().catch(error => {
  console.error(error.message);
  process.exitCode = 1;
});
