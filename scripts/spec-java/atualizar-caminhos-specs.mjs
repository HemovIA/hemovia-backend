// Atualiza os caminhos citados pelas specs depois da movimentação por contexto (feature ddd-parte3, T-080).
// Lê scripts/spec-java/mapa-contextos.json e reescreve "Arquivos:" dos tasks.md, os srcGlobs do
// onpspec.config.json e as classes de teste do manifesto JUnit. Não muda regras nem critérios.
import { readFileSync, writeFileSync, readdirSync, existsSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../..');
const prefixo = 'api/src/main/java/com/hemovia/api/';
const mapa = JSON.parse(readFileSync(path.join(root, 'scripts/spec-java/mapa-contextos.json'), 'utf8'));
const testesMovidos = {
  'api/src/test/java/com/hemovia/api/service/usecase/transport/StopSequenceOptimizerTest.java':
    'api/src/test/java/com/hemovia/api/expedicao/service/usecase/StopSequenceOptimizerTest.java',
};
const classesDeTesteMovidas = {
  'com.hemovia.api.service.usecase.transport.StopSequenceOptimizerTest': 'com.hemovia.api.expedicao.service.usecase.StopSequenceOptimizerTest',
};

function paraRegex(glob) {
  const corpo = glob.replace(/[.+^${}()|[\]\\]/g, '\\$&').replace(/\*\*/g, '\u0000').replace(/\*/g, '[^/]*').replace(/\u0000/g, '.*');
  return new RegExp(`^${corpo}$`);
}

// Um caminho ou glob antigo vira um ou mais caminhos novos
function novosCaminhos(caminho) {
  if (testesMovidos[caminho]) return [testesMovidos[caminho]];
  if (!caminho.startsWith(prefixo)) return [caminho];
  const relativo = caminho.slice(prefixo.length);
  if (!relativo.includes('*')) {
    const destino = mapa[relativo];
    if (!destino) return [caminho];
    return destino === 'remover' ? [] : [prefixo + destino];
  }
  const regex = paraRegex(relativo);
  const casados = Object.entries(mapa).filter(([antigo, novo]) => regex.test(antigo) && novo !== 'remover').map(([, novo]) => prefixo + novo);
  // Glob que já aponta para a estrutura nova (ou nada casou) fica como está
  return casados.length ? [...new Set(casados)].sort() : [caminho];
}

let alterados = 0;
for (const feature of readdirSync(path.join(root, '.spec/features'))) {
  const arquivo = path.join(root, '.spec/features', feature, 'tasks.md');
  if (!existsSync(arquivo) || feature === 'ddd-parte3') continue;
  const texto = readFileSync(arquivo, 'utf8');
  const novo = texto.replace(/^(- Arquivos: )(.*)$/gm, (_, rotulo, lista) => {
    const caminhos = lista.split(',').map(c => c.trim()).filter(Boolean).flatMap(novosCaminhos);
    return rotulo + [...new Set(caminhos)].join(', ');
  });
  if (novo !== texto) { writeFileSync(arquivo, novo); alterados++; }
}

const configuracao = path.join(root, 'onpspec.config.json');
const config = JSON.parse(readFileSync(configuracao, 'utf8'));
config.srcGlobs = [...new Set(config.srcGlobs.flatMap(novosCaminhos))];
writeFileSync(configuracao, JSON.stringify(config, null, 2) + '\n');

const manifestoArquivo = path.join(root, 'scripts/spec-java/acceptance-cases.json');
let manifesto = readFileSync(manifestoArquivo, 'utf8');
for (const [antiga, nova] of Object.entries(classesDeTesteMovidas)) manifesto = manifesto.replaceAll(antiga + '#', nova + '#');
writeFileSync(manifestoArquivo, manifesto);
console.log(`${alterados} tasks.md atualizados; srcGlobs: ${config.srcGlobs.length}`);
