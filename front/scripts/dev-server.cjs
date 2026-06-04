const { spawn } = require('child_process')
const path = require('path')

const PORT_FLAG_ALIASES = new Set(['--port', '-p'])

function normalizeServeArgs (rawArgs) {
  const args = []
  const input = rawArgs[0] === 'serve' ? rawArgs.slice(1) : rawArgs

  for (let index = 0; index < input.length; index += 1) {
    const arg = input[index]

    if (arg === '--') {
      continue
    }

    if (arg.startsWith('--port=')) {
      args.push('--port', arg.slice('--port='.length))
      continue
    }

    if (PORT_FLAG_ALIASES.has(arg)) {
      args.push('--port')

      if (index + 1 < input.length) {
        args.push(input[index + 1])
        index += 1
      }

      continue
    }

    args.push(arg)
  }

  return args
}

function findPortArg (args) {
  for (let index = 0; index < args.length; index += 1) {
    if (args[index] === '--port') {
      return args[index + 1]
    }
  }

  return null
}

function resolvePort (args, env = process.env) {
  const port = findPortArg(args) || env.PORT

  if (!port) {
    return null
  }

  const portNumber = Number(port)

  if (!Number.isInteger(portNumber) || portNumber < 1 || portNumber > 65535) {
    throw new Error(`请提供 1-65535 范围内的有效端口，当前值: ${port}`)
  }

  return String(portNumber)
}

function hasPortArg (args) {
  return findPortArg(args) !== null
}

function start () {
  const args = normalizeServeArgs(process.argv.slice(2))
  const port = resolvePort(args, process.env)
  const cliPath = path.resolve(__dirname, '../node_modules/@vue/cli-service/bin/vue-cli-service.js')
  const serveArgs = ['serve', ...args]

  if (port && !hasPortArg(args)) {
    serveArgs.push('--port', port)
  }

  const child = spawn(process.execPath, [cliPath, ...serveArgs], {
    stdio: 'inherit',
    env: {
      ...process.env,
      PORT: port || process.env.PORT || ''
    }
  })

  child.on('exit', (code, signal) => {
    if (signal) {
      process.kill(process.pid, signal)
      return
    }

    process.exit(code || 0)
  })
}

if (require.main === module) {
  try {
    start()
  } catch (error) {
    console.error(error.message)
    process.exit(1)
  }
}

module.exports = {
  normalizeServeArgs,
  resolvePort
}
