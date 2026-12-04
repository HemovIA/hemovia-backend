#include <math.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

typedef enum { ABO_O, ABO_A, ABO_B, ABO_AB } Abo;
typedef enum { RH_NEGATIVE, RH_POSITIVE } Rh;

typedef struct {
    char id[32];
    Abo abo;
    Rh rh;
    int expiration_day;
    double x_km;
    double y_km;
} BloodBag;

typedef struct BagNode {
    BloodBag value;
    struct BagNode *next;
} BagNode;

#define HASH_BUCKETS 31
typedef struct {
    BagNode *buckets[HASH_BUCKETS];
    size_t size;
} StockHash;

typedef struct FefoNode {
    BloodBag *bag;
    struct FefoNode *next;
} FefoNode;

typedef struct {
    const char *name;
    double x_km;
    double y_km;
} Stop;

typedef struct {
    Abo recipient_abo;
    Rh recipient_rh;
    size_t quantity;
    int today;
} HospitalRequest;

static int abo_compatible(Abo donor, Abo recipient) {
    switch (donor) {
        case ABO_O: return 1;
        case ABO_A: return recipient == ABO_A || recipient == ABO_AB;
        case ABO_B: return recipient == ABO_B || recipient == ABO_AB;
        case ABO_AB: return recipient == ABO_AB;
    }
    return 0;
}

static void build_compatibility_matrix(int matrix[8][8]) {
    for (int donor = 0; donor < 8; donor++) {
        Abo donor_abo = (Abo)(donor / 2);
        Rh donor_rh = (Rh)(donor % 2);
        for (int recipient = 0; recipient < 8; recipient++) {
            Abo recipient_abo = (Abo)(recipient / 2);
            Rh recipient_rh = (Rh)(recipient % 2);
            matrix[donor][recipient] = abo_compatible(donor_abo, recipient_abo)
                    && (donor_rh == RH_NEGATIVE || recipient_rh == RH_POSITIVE);
        }
    }
}

static int blood_index(Abo abo, Rh rh) { return (int)abo * 2 + (int)rh; }

static uint64_t hash_id(const char *text) {
    uint64_t hash = UINT64_C(14695981039346656037);
    while (*text) {
        hash ^= (unsigned char)*text++;
        hash *= 1099511628211UL;
    }
    return hash;
}

static int stock_put(StockHash *stock, const BloodBag *bag) {
    size_t bucket = (size_t)(hash_id(bag->id) % HASH_BUCKETS);
    for (BagNode *node = stock->buckets[bucket]; node; node = node->next) {
        if (strcmp(node->value.id, bag->id) == 0) return 0;
    }
    BagNode *node = malloc(sizeof *node);
    if (!node) return 0;
    node->value = *bag;
    node->next = stock->buckets[bucket];
    stock->buckets[bucket] = node;
    stock->size++;
    return 1;
}

static BloodBag *stock_find(StockHash *stock, const char *id) {
    size_t bucket = (size_t)(hash_id(id) % HASH_BUCKETS);
    for (BagNode *node = stock->buckets[bucket]; node; node = node->next) {
        if (strcmp(node->value.id, id) == 0) return &node->value;
    }
    return NULL;
}

static void stock_destroy(StockHash *stock) {
    for (size_t i = 0; i < HASH_BUCKETS; i++) {
        BagNode *node = stock->buckets[i];
        while (node) {
            BagNode *next = node->next;
            free(node);
            node = next;
        }
    }
    stock->size = 0;
}

static int fefo_insert(FefoNode **head, BloodBag *bag) {
    FefoNode *node = malloc(sizeof *node);
    if (!node) return 0;
    node->bag = bag;
    FefoNode **cursor = head;
    while (*cursor && (*cursor)->bag->expiration_day <= bag->expiration_day) {
        cursor = &(*cursor)->next;
    }
    node->next = *cursor;
    *cursor = node;
    return 1;
}

static void fefo_destroy(FefoNode *head) {
    while (head) {
        FefoNode *next = head->next;
        free(head);
        head = next;
    }
}

static size_t select_compatible_fefo(StockHash *stock, int matrix[8][8],
                                     const HospitalRequest *request, FefoNode **ordered) {
    size_t eligible = 0;
    int recipient = blood_index(request->recipient_abo, request->recipient_rh);
    for (size_t bucket = 0; bucket < HASH_BUCKETS; bucket++) {
        for (BagNode *node = stock->buckets[bucket]; node; node = node->next) {
            BloodBag *bag = &node->value;
            int donor = blood_index(bag->abo, bag->rh);
            if (bag->expiration_day > request->today && matrix[donor][recipient]) {
                if (!fefo_insert(ordered, bag)) return SIZE_MAX;
                eligible++;
            }
        }
    }
    return eligible;
}

/* Heurística de vizinho mais próximo; distâncias já estão em km no plano sintético. */
static int nearest_neighbor(const Stop *stops, size_t count, double origin_x, double origin_y,
                            size_t *route, double *total_distance) {
    if (count == 0) return 0;
    unsigned char *visited = calloc(count, sizeof *visited);
    if (!visited) return 0;
    double x = origin_x, y = origin_y;
    *total_distance = 0.0;
    for (size_t step = 0; step < count; step++) {
        size_t closest = count;
        double closest_distance = INFINITY;
        for (size_t candidate = 0; candidate < count; candidate++) {
            if (visited[candidate]) continue;
            double dx = stops[candidate].x_km - x;
            double dy = stops[candidate].y_km - y;
            double distance = sqrt(dx * dx + dy * dy);
            if (distance < closest_distance) {
                closest_distance = distance;
                closest = candidate;
            }
        }
        if (closest == count) { free(visited); return 0; }
        route[step] = closest;
        visited[closest] = 1;
        *total_distance += closest_distance;
        x = stops[closest].x_km;
        y = stops[closest].y_km;
    }
    free(visited);
    return 1;
}

static const char *abo_name(Abo abo) {
    static const char *names[] = {"O", "A", "B", "AB"};
    return names[abo];
}

int main(void) {
    StockHash stock = {0};
    int compatibility[8][8];
    build_compatibility_matrix(compatibility);
    BloodBag bags[] = {
        {"BAG-01", ABO_A, RH_POSITIVE, 40, 0.0, 0.0},
        {"BAG-02", ABO_O, RH_NEGATIVE, 12, 0.0, 0.0},
        {"BAG-03", ABO_B, RH_POSITIVE, 18, 0.0, 0.0},
        {"BAG-04", ABO_O, RH_POSITIVE, 5, 0.0, 0.0}
    };
    for (size_t i = 0; i < sizeof bags / sizeof bags[0]; i++) {
        if (!stock_put(&stock, &bags[i])) { stock_destroy(&stock); return EXIT_FAILURE; }
    }

    HospitalRequest request = {ABO_A, RH_POSITIVE, 2, 1};
    FefoNode *ordered = NULL;
    size_t eligible = select_compatible_fefo(&stock, compatibility, &request, &ordered);
    if (eligible == SIZE_MAX || eligible < request.quantity) {
        fprintf(stderr, "Estoque compatível insuficiente.\n");
        fefo_destroy(ordered); stock_destroy(&stock); return EXIT_FAILURE;
    }
    printf("Bolsas selecionadas para receptor %s+: ", abo_name(request.recipient_abo));
    size_t allocated = 0;
    for (FefoNode *node = ordered; node && allocated < request.quantity; node = node->next) {
        printf("%s (dia %d)%s", node->bag->id, node->bag->expiration_day,
               ++allocated < request.quantity ? ", " : "\n");
    }
    printf("Busca hash por BAG-02: %s\n", stock_find(&stock, "BAG-02") ? "encontrada" : "ausente");

    /* A alocação de um pedido único tem um destino. Para mostrar o roteador
       multi-parada usado pelo planejamento de viagem, as paradas são destinos
       das requisições abertas selecionadas para a mesma viagem. */
    const Stop stops[] = {{"Hospital A", 8.0, 2.0}, {"Hospital B", 3.0, 1.0}, {"Hospital C", 5.0, 7.0}};
    size_t route[sizeof stops / sizeof stops[0]];
    double distance = 0.0;
    if (!nearest_neighbor(stops, sizeof stops / sizeof stops[0], 0.0, 0.0, route, &distance)) {
        fefo_destroy(ordered); stock_destroy(&stock); return EXIT_FAILURE;
    }
    printf("Rota por vizinho mais próximo: Hemocentro");
    for (size_t i = 0; i < sizeof stops / sizeof stops[0]; i++) printf(" -> %s", stops[route[i]].name);
    printf(" (%.2f km no plano sintético)\n", distance);

    fefo_destroy(ordered);
    stock_destroy(&stock);
    return EXIT_SUCCESS;
}
