# language: pt
@POOUS06 @ddd-parte3
Funcionalidade: Alocar bolsas de hemácias para uma requisição
  O contexto Requisições pede a reserva ao contexto Estoque pela interface ReservaDeBolsas.
  O agregado Alocacao confirma todas as bolsas elegíveis em ordem FEFO ou rejeita a operação inteira.

  @AC-031
  Cenário: @spec:AC-163 Manter o pedido pendente quando faltam bolsas elegíveis
    Dado que uma operadora do hemocentro está autenticada
    E há uma requisição pendente de 5 bolsas de hemácias AB negativo
    E o hemocentro tem apenas 2 bolsas elegíveis para essa requisição
    Quando a operadora solicita a alocação com CSRF válido
    Então a API responde 409 com o código "INSUFFICIENT_INVENTORY"
    E a requisição continua em "PENDING"
    E as 2 bolsas continuam em "AVAILABLE"
    E nenhuma alocação ou reserva é gravada para a requisição

  @AC-030
  Cenário: @spec:AC-164 Reservar as bolsas que vencem primeiro
    Dado que uma operadora do hemocentro está autenticada
    E há uma requisição pendente de 2 bolsas de hemácias A positivo
    E o hemocentro tem bolsas elegíveis que vencem em 3, 10 e 30 dias
    E há uma bolsa B positivo com validade em 1 dia, incompatível com a requisição
    Quando a operadora solicita a alocação com CSRF válido
    Então a API responde 201
    E a resposta contém a rota calculada para o hospital
    E as bolsas que vencem em 3 e 10 dias ficam em "RESERVED"
    E a bolsa que vence em 30 dias continua em "AVAILABLE"
    E a bolsa incompatível continua em "AVAILABLE"
    E a requisição fica em "ALLOCATED"
