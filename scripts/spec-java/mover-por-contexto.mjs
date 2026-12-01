// Move as classes da API para com.hemovia.api.<contexto>.<camada> (feature ddd-parte3, T-076).
// Uso: node scripts/spec-java/mover-por-contexto.mjs [--aplicar]
// Sem --aplicar só grava o mapa em scripts/spec-java/mapa-contextos.json.
import { readFileSync, writeFileSync, readdirSync, statSync, mkdirSync, renameSync, rmSync, existsSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../..');
const base = path.join(root, 'api/src/main/java/com/hemovia/api');
const testBase = path.join(root, 'api/src/test/java');
const aplicar = process.argv.includes('--aplicar');

const porClasse = {
  // controller
  'controller/AuthController': 'identidade', 'controller/UserController': 'identidade',
  'controller/BloodBagController': 'estoque', 'controller/DonationController': 'estoque',
  'controller/BloodCenterController': 'rede', 'controller/HospitalController': 'rede',
  'controller/BloodRequestController': 'requisicoes',
  'controller/DonationChatController': 'doacao', 'controller/DonorController': 'doacao',
  'controller/StatisticsController': 'estatisticas',
  'controller/config/DonationChatRequestConfiguration': 'doacao',
  'controller/security/JwtCookieAuthenticationFilter': 'identidade', 'controller/security/SecurityConfig': 'identidade',
  'controller/security/SecurityContextCurrentUserProvider': 'identidade', 'controller/security/SessionCookies': 'identidade',
  // dto
  'dto/internal/DemandCount': 'estatisticas', 'dto/internal/InventoryCount': 'estatisticas',
  'dto/internal/IssuedToken': 'identidade', 'dto/internal/SessionTokens': 'identidade',
  'dto/internal/NewBloodRequest': 'requisicoes', 'dto/internal/RequestQuery': 'requisicoes',
  'dto/request/BloodBagRequest': 'estoque', 'dto/request/DonationRequest': 'estoque',
  'dto/request/BloodCenterRequest': 'rede', 'dto/request/HospitalRequest': 'rede',
  'dto/request/ChangeUserRoleRequest': 'identidade', 'dto/request/CreateUserRequest': 'identidade',
  'dto/request/LoginRequest': 'identidade', 'dto/request/UpdateUserRequest': 'identidade',
  'dto/request/ConfirmDonorRegistrationRequest': 'identidade', 'dto/request/StartDonorRegistrationRequest': 'identidade',
  'dto/request/CreateBloodRequest': 'requisicoes',
  'dto/request/DonationChatRequest': 'doacao', 'dto/request/DonorRequest': 'doacao',
  'dto/request/QueryPage': 'compartilhado',
  'dto/response/AllocationResponse': 'requisicoes',
  'dto/response/ApiError': 'compartilhado', 'dto/response/PageResponse': 'compartilhado',
  'dto/response/GeoJsonLineString': 'compartilhado',
  'dto/response/BloodBagResponse': 'estoque', 'dto/response/DonationResponse': 'estoque',
  'dto/response/BloodCenterResponse': 'rede', 'dto/response/HospitalResponse': 'rede',
  'dto/response/BloodRequestDetailsResponse': 'requisicoes', 'dto/response/BloodRequestResponse': 'requisicoes',
  'dto/response/BloodRequestSummaryResponse': 'requisicoes',
  'dto/response/DonationChatResponse': 'doacao', 'dto/response/DonorResponse': 'doacao',
  'dto/response/UserResponse': 'identidade',
  // model
  'model/algorithm/structure/HospitalRequest': 'requisicoes', 'model/algorithm/structure/HospitalRequestQueue': 'requisicoes',
  'model/algorithm/structure/EmptyQueueException': 'requisicoes',
  'model/entity/Allocation': 'estoque', 'model/entity/AllocationItem': 'estoque', 'model/entity/BloodBag': 'estoque',
  'model/entity/Donation': 'estoque', 'model/entity/StockMovement': 'estoque',
  'model/entity/BloodCenter': 'rede', 'model/entity/Hospital': 'rede',
  'model/entity/BloodRequest': 'requisicoes',
  'model/entity/Person': 'doacao',
  'model/entity/UserEntity': 'identidade', 'model/entity/RefreshTokenEntity': 'identidade',
  'model/enums/AllocationStatus': 'estoque', 'model/enums/BloodBagStatus': 'estoque',
  'model/enums/MovementType': 'estoque', 'model/enums/ReservationStatus': 'estoque',
  'model/enums/BloodComponent': 'compartilhado', 'model/enums/BloodType': 'compartilhado', 'model/enums/RhFactor': 'compartilhado',
  'model/enums/RequestPriority': 'requisicoes', 'model/enums/RequestStatus': 'requisicoes',
  'model/enums/Role': 'identidade', 'model/enums/TransportStatus': 'expedicao',
  'model/exception/BloodBagExpiredException': 'estoque', 'model/exception/InsufficientInventoryException': 'estoque',
  'model/exception/RequestAlreadyProcessedException': 'requisicoes',
  'model/exception/DonationChatUnavailableException': 'doacao',
  'model/exception/InvalidCredentialsException': 'identidade', 'model/exception/RegistrationUnavailableException': 'identidade',
  'model/exception/InvalidRouteException': 'expedicao', 'model/exception/RoutingProviderUnavailableException': 'expedicao',
  'model/exception/VehicleUnavailableException': 'expedicao',
  'model/AuthenticatedUser': 'identidade', 'model/User': 'identidade', 'model/RefreshToken': 'identidade',
  'model/RoadSegment': 'expedicao',
  // repository
  'repository/adapter/BloodRequestQueryStoreAdapter': 'requisicoes', 'repository/adapter/BloodRequestStoreAdapter': 'requisicoes',
  'repository/adapter/RequestCancellationStoreAdapter': 'requisicoes', 'repository/adapter/RequestAllocationStoreAdapter': 'estoque',
  'repository/adapter/DonorRegistrationStore': 'identidade', 'repository/adapter/LinkedResourceCheckerAdapter': 'identidade',
  'repository/adapter/RefreshTokenRepositoryAdapter': 'identidade', 'repository/adapter/UserRepositoryAdapter': 'identidade',
  'repository/adapter/HospitalQueryStoreAdapter': 'rede',
  'repository/adapter/StatisticsStoreAdapter': 'estatisticas',
  'repository/jpa/AllocationItemRepository': 'estoque', 'repository/jpa/AllocationRepository': 'estoque',
  'repository/jpa/BloodBagRepository': 'estoque', 'repository/jpa/DonationRepository': 'estoque',
  'repository/jpa/StockMovementRepository': 'estoque',
  'repository/jpa/BloodCenterRepository': 'rede', 'repository/jpa/HospitalRepository': 'rede',
  'repository/jpa/BloodRequestRepository': 'requisicoes', 'repository/jpa/PersonRepository': 'doacao',
  'repository/jpa/SpringDataRefreshTokenRepository': 'identidade', 'repository/jpa/SpringDataUserRepository': 'identidade',
  'repository/mapper/RefreshTokenPersistenceMapper': 'identidade', 'repository/mapper/UserPersistenceMapper': 'identidade',
  'repository/mapper/RoadGeometryCodec': 'expedicao',
  'repository/port/BloodRequestQueryStore': 'requisicoes', 'repository/port/BloodRequestStore': 'requisicoes',
  'repository/port/RequestCancellationStore': 'requisicoes', 'repository/port/RequestAllocationStore': 'estoque',
  'repository/port/HospitalQueryStore': 'rede',
  'repository/port/LinkedResourceChecker': 'identidade', 'repository/port/RefreshTokenRepository': 'identidade',
  'repository/port/UserRepository': 'identidade',
  'repository/port/StatisticsStore': 'estatisticas',
  // service
  'service/config/AdminBootstrapRunner': 'identidade',
  'service/config/DonationChatConfiguration': 'doacao', 'service/config/DonationChatProperties': 'doacao',
  'service/config/RoutingConfiguration': 'expedicao', 'service/config/RoutingProperties': 'expedicao',
  'service/port/output/AccessTokenIssuer': 'identidade', 'service/port/output/AdminBootstrapSettings': 'identidade',
  'service/port/output/OpaqueTokenGenerator': 'identidade', 'service/port/output/PasswordHasher': 'identidade',
  'service/port/output/RegistrationEmailSender': 'identidade', 'service/port/output/SessionPolicy': 'identidade',
  'service/port/output/TokenHasher': 'identidade',
  'service/port/output/DonationChatInterpreter': 'doacao', 'service/port/output/RoadRoutingProvider': 'expedicao',
};

// Regras por pacote quando a classe não aparece acima
const porPacote = [
  ['controller/handler', 'compartilhado'], ['controller/config', 'compartilhado'], ['controller/security', 'identidade'],
  ['controller', 'expedicao'],
  ['dto/internal', 'expedicao'], ['dto/request', 'expedicao'], ['dto/response', null],
  ['model/algorithm/compatibility', 'estoque'], ['model/algorithm/priority', 'estoque'],
  ['model/algorithm/graph', 'expedicao'], ['model/algorithm/statistics', 'estatisticas'],
  ['model/algorithm/structure', 'estoque'],
  ['model/entity', 'expedicao'], ['model/exception', 'compartilhado'], ['model/valueobject', 'compartilhado'],
  ['model/enums', null],
  ['repository/adapter', 'expedicao'], ['repository/jpa', 'expedicao'], ['repository/port', 'expedicao'],
  ['service/chat', 'doacao'], ['service/routing', 'expedicao'], ['service/security', 'identidade'],
  ['service/observability', 'compartilhado'], ['service/config', 'compartilhado'], ['service/port/output', 'compartilhado'],
  ['service/usecase/auth', 'identidade'], ['service/usecase/user', 'identidade'],
  ['service/usecase/bloodcenter', 'rede'], ['service/usecase/hospital', 'rede'],
  ['service/usecase/chat', 'doacao'], ['service/usecase/donor', 'doacao'],
  ['service/usecase/inventory', 'estoque'], ['service/usecase/request', 'requisicoes'],
  ['service/usecase/route', 'expedicao'], ['service/usecase/transport', 'expedicao'], ['service/usecase/vehicle', 'expedicao'],
  ['service/usecase/statistics', 'estatisticas'],
];
const pacotesCompartilhados = new Set(['controller/handler', 'controller/config', 'dto/request', 'dto/response',
  'model/enums', 'model/exception', 'model/valueobject', 'service/config', 'service/port/output']);
const respostasEstatisticas =/Inventory|Demand|BloodTypeInventory|ComponentInventory/;
const respostasExpedicao = /Route|Transport|Trip|Vehicle/;

function listar(dir) {
  return readdirSync(dir).flatMap(nome => {
    const p = path.join(dir, nome);
    return statSync(p).isDirectory() ? listar(p) : [p];
  });
}
const rel = p => path.relative(base, p).replaceAll('\\', '/');

function destino(relativo) {
  const semExt = relativo.replace(/\.java$/, '');
  const pacote = path.posix.dirname(semExt);
  const classe = path.posix.basename(semExt);
  if (pacote === '.' || pacote.split('/')[0] === 'estoque') return null;
  let contexto = porClasse[semExt];
  // A descrição de camada só continua onde o compartilhado ainda tem classes; cada contexto ganha a sua
  if (classe === 'package-info') return pacotesCompartilhados.has(pacote) ? `compartilhado/${pacote}/package-info.java` : 'remover';
  if (!contexto) {
    const regra = porPacote.find(([p]) => pacote === p);
    if (!regra) throw new Error(`sem contexto para ${relativo}`);
    contexto = regra[1];
    if (pacote === 'dto/response') contexto = respostasEstatisticas.test(classe) ? 'estatisticas' : respostasExpedicao.test(classe) ? 'expedicao' : null;
    if (!contexto) throw new Error(`sem contexto para ${relativo}`);
  }
  // Casos de uso perdem o subpacote antigo: o contexto passa a ser o agrupamento
  let camada = pacote.startsWith('service/usecase/') ? 'service/usecase' : pacote;
  return `${contexto}/${camada}/${classe}.java`;
}

const fontes = listar(base).filter(f => f.endsWith('.java'));
const mapa = {};
for (const f of fontes) {
  const r = rel(f);
  const d = destino(r);
  if (d) mapa[r] = d;
}
const fqn = r => 'com.hemovia.api.' + r.replace(/\.java$/, '').replaceAll('/', '.');
const pacoteDe = r => fqn(r).replace(/\.[^.]+$/, '');

writeFileSync(path.join(root, 'scripts/spec-java/mapa-contextos.json'), JSON.stringify(mapa, null, 2) + '\n');
if (!aplicar) { console.log(`${Object.keys(mapa).length} arquivos mapeados`); process.exit(0); }

// Tabela de classes: FQN antigo -> FQN novo, e classes por pacote antigo
const classes = new Map();
const porPacoteAntigo = new Map();
for (const f of fontes) {
  const r = rel(f);
  if (r.endsWith('package-info.java')) continue;
  const novo = mapa[r] && mapa[r] !== 'remover' ? fqn(mapa[r]) : fqn(r);
  classes.set(fqn(r), novo);
  const pkg = pacoteDe(r);
  if (!porPacoteAntigo.has(pkg)) porPacoteAntigo.set(pkg, []);
  porPacoteAntigo.get(pkg).push({ antigo: fqn(r), novo, simples: path.posix.basename(r, '.java') });
}
const antigosOrdenados = [...classes.keys()].filter(k => classes.get(k) !== k).sort((a, b) => b.length - a.length);

function reescrever(texto, pacoteAntigoDoArquivo, pacoteNovoDoArquivo, proprioSimples) {
  const importsExistentes = new Set([...texto.matchAll(/^import\s+(?:static\s+)?([\w.]+)\s*;/gm)].map(m => m[1].split('.').pop()));
  const adicionar = new Set();
  // Imports curinga de pacotes nossos viram imports explícitos das classes usadas
  texto = texto.replace(/^import\s+(com\.hemovia\.api[\w.]*)\.\*\s*;\s*\n/gm, (_, pkg) => {
    for (const c of porPacoteAntigo.get(pkg) ?? []) {
      if (new RegExp(`\\b${c.simples}\\b`).test(texto)) adicionar.add(c.novo);
    }
    return '';
  });
  // Nomes totalmente qualificados (imports e uso direto)
  for (const antigo of antigosOrdenados) {
    if (!texto.includes(antigo)) continue;
    texto = texto.replace(new RegExp(antigo.replaceAll('.', '\\.') + '(?![\\w])', 'g'), classes.get(antigo));
  }
  // Classes que eram do mesmo pacote e agora estão em outro precisam de import
  const corpo = texto.replace(/^(package|import)\s.*$/gm, '');
  for (const c of porPacoteAntigo.get(pacoteAntigoDoArquivo) ?? []) {
    if (c.simples === proprioSimples) continue;
    const pacoteNovoDaClasse = c.novo.replace(/\.[^.]+$/, '');
    if (pacoteNovoDaClasse === pacoteNovoDoArquivo) continue;
    if (importsExistentes.has(c.simples)) continue;
    if (new RegExp(`(?<![\\w.])${c.simples}(?![\\w])`).test(corpo)) adicionar.add(c.novo);
  }
  for (const a of [...adicionar]) {
    if (a.replace(/\.[^.]+$/, '') === pacoteNovoDoArquivo) adicionar.delete(a);
    if (texto.includes(`import ${a};`)) adicionar.delete(a);
  }
  if (adicionar.size) {
    const linhas = [...adicionar].sort().map(a => `import ${a};`).join('\n') + '\n';
    texto = texto.replace(/^(package\s+[\w.]+\s*;\s*\n)/m, `$1\n${linhas}`);
  }
  return texto;
}

// Reescreve os arquivos de produção e os move
for (const f of fontes) {
  const r = rel(f);
  const d = mapa[r];
  let texto = readFileSync(f, 'utf8');
  if (d === 'remover') { rmSync(f); continue; }
  const pacoteAntigo = pacoteDe(r);
  const pacoteNovo = d ? pacoteDe(d) : pacoteAntigo;
  if (d) texto = texto.replace(/^package\s+[\w.]+\s*;/m, `package ${pacoteNovo};`);
  texto = reescrever(texto, pacoteAntigo, pacoteNovo, path.posix.basename(r, '.java'));
  const alvo = d ? path.join(base, d) : f;
  mkdirSync(path.dirname(alvo), { recursive: true });
  writeFileSync(alvo, texto);
  if (d) rmSync(f);
}
// Testes continuam no lugar; só os imports e os caminhos citados mudam
for (const f of listar(testBase).filter(f => f.endsWith('.java'))) {
  let texto = readFileSync(f, 'utf8');
  const pacote = (texto.match(/^package\s+([\w.]+)\s*;/m) ?? [])[1];
  let novo = reescrever(texto, pacote, pacote, path.basename(f, '.java'));
  for (const [antigo, d] of Object.entries(mapa)) {
    if (d === 'remover') continue;
    novo = novo.replaceAll(`main/java/com/hemovia/api/${antigo}`, `main/java/com/hemovia/api/${d}`);
  }
  if (novo !== texto) writeFileSync(f, novo);
}
// Remove diretórios vazios
function limpar(dir) {
  for (const nome of readdirSync(dir)) {
    const p = path.join(dir, nome);
    if (statSync(p).isDirectory()) limpar(p);
  }
  if (!readdirSync(dir).length) rmSync(dir, { recursive: true });
}
limpar(base);
console.log(`${Object.keys(mapa).length} arquivos movidos`);
