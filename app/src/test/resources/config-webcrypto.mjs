// Run with Node 22 and redirect stdout to config-webcrypto.json. Synthetic values only.
import { webcrypto } from 'node:crypto'
const { subtle } = webcrypto
const utf8 = s => new TextEncoder().encode(s)
const master = await subtle.importKey('raw', utf8(' lås🔒 '), 'PBKDF2', false, ['deriveKey'])
async function field(value) {
  const salt = webcrypto.getRandomValues(new Uint8Array(16))
  const iv = webcrypto.getRandomValues(new Uint8Array(12))
  const key = await subtle.deriveKey({name:'PBKDF2', salt, iterations:600000, hash:'SHA-256'},
    master, {name:'AES-GCM', length:256}, false, ['encrypt'])
  const ciphertext = await subtle.encrypt({name:'AES-GCM', iv}, key, utf8(value))
  const encode = bytes => Buffer.from(bytes).toString('base64url')
  return { salt:encode(salt), iv:encode(iv), ciphertext:encode(ciphertext) }
}
console.log(JSON.stringify({version:1, unlockWithSignIn:true, future:{enabled:true}, accounts:[{
  name:'Hjem', url:await field('https://dav.example.invalid/prefix/'),
  username:await field('søren'), password:await field('päss🔑'), headers:{},
  proxyUrl:'https://ignored.invalid', extension:42
}]}, null, 2))
