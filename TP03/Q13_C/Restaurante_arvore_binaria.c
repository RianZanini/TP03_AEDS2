#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

#define MAX_LINE 512
#define MAX_STR 128
#define MAX_TIPOS 8
#define MATRICULA "844545"

typedef struct {
    int ano;
    int mes;
    int dia;
} Data;

typedef struct {
    int hora;
    int minuto;
} Hora;

typedef struct {
    int id;
    char nome[MAX_STR];
    char cidade[MAX_STR];
    int capacidade;
    double avaliacao;
    char tipos[MAX_TIPOS][MAX_STR];
    int quantidadeTipos;
    int faixaPreco;
    Hora abertura;
    Hora fechamento;
    Data dataAbertura;
    int aberto;
} Restaurante;

typedef struct {
    Restaurante *array;
    int tamanho;
    int capacidade;
} BaseRestaurantes;

typedef struct No {
    Restaurante elemento;
    struct No *esq;
    struct No *dir;
} No;

static long comparacoes = 0;

static void removerQuebraLinha(char *s) {
    s[strcspn(s, "\r\n")] = '\0';
}

static Hora parseHora(const char *s) {
    Hora hora;
    sscanf(s, "%d:%d", &hora.hora, &hora.minuto);
    return hora;
}

static Data parseData(const char *s) {
    Data data;
    sscanf(s, "%d-%d-%d", &data.ano, &data.mes, &data.dia);
    return data;
}

static void iniciarBase(BaseRestaurantes *base) {
    base->tamanho = 0;
    base->capacidade = 512;
    base->array = (Restaurante *) malloc((size_t) base->capacidade * sizeof(Restaurante));

    if (base->array == NULL) {
        fprintf(stderr, "Erro ao alocar memoria.\n");
        exit(1);
    }
}

static void adicionarBase(BaseRestaurantes *base, Restaurante restaurante) {
    if (base->tamanho == base->capacidade) {
        base->capacidade *= 2;
        base->array = (Restaurante *) realloc(base->array, (size_t) base->capacidade * sizeof(Restaurante));

        if (base->array == NULL) {
            fprintf(stderr, "Erro ao realocar memoria.\n");
            exit(1);
        }
    }

    base->array[base->tamanho++] = restaurante;
}

static Restaurante parseRestaurante(char *linha) {
    Restaurante restaurante;
    char *campos[10];
    char *token;
    int i = 0;
    char aux[MAX_STR];

    removerQuebraLinha(linha);
    token = strtok(linha, ",");

    while (token != NULL && i < 10) {
        campos[i++] = token;
        token = strtok(NULL, ",");
    }

    restaurante.id = atoi(campos[0]);
    strcpy(restaurante.nome, campos[1]);
    strcpy(restaurante.cidade, campos[2]);
    restaurante.capacidade = atoi(campos[3]);
    restaurante.avaliacao = atof(campos[4]);
    restaurante.faixaPreco = (int) strlen(campos[6]);
    restaurante.dataAbertura = parseData(campos[8]);
    restaurante.aberto = (strcmp(campos[9], "true") == 0);

    strcpy(aux, campos[5]);
    restaurante.quantidadeTipos = 0;
    token = strtok(aux, ";");
    while (token != NULL && restaurante.quantidadeTipos < MAX_TIPOS) {
        strcpy(restaurante.tipos[restaurante.quantidadeTipos++], token);
        token = strtok(NULL, ";");
    }

    strcpy(aux, campos[7]);
    token = strtok(aux, "-");
    restaurante.abertura = parseHora(token);
    token = strtok(NULL, "-");
    restaurante.fechamento = parseHora(token);

    return restaurante;
}

static int lerCsv(BaseRestaurantes *base, const char *caminho) {
    FILE *arquivo = fopen(caminho, "r");
    char linha[MAX_LINE];

    if (arquivo == NULL) {
        return 0;
    }

    fgets(linha, sizeof(linha), arquivo);
    while (fgets(linha, sizeof(linha), arquivo) != NULL) {
        adicionarBase(base, parseRestaurante(linha));
    }

    fclose(arquivo);
    return 1;
}

static void carregarCsv(BaseRestaurantes *base) {
    const char *caminhos[] = {
        "../restaurantes.csv",
        "restaurantes.csv",
        "./restaurantes.csv",
        "../../TP02/Q1_C/restaurantes.csv",
        "/tmp/restaurantes.csv"
    };
    int quantidade = (int) (sizeof(caminhos) / sizeof(caminhos[0]));

    for (int i = 0; i < quantidade; i++) {
        if (lerCsv(base, caminhos[i])) {
            return;
        }
    }

    fprintf(stderr, "Nao foi possivel abrir o arquivo restaurantes.csv\n");
    exit(1);
}

static Restaurante *buscarPorId(BaseRestaurantes *base, int id) {
    for (int i = 0; i < base->tamanho; i++) {
        if (base->array[i].id == id) {
            return &base->array[i];
        }
    }
    return NULL;
}

static No *novoNo(Restaurante restaurante) {
    No *no = (No *) malloc(sizeof(No));

    if (no == NULL) {
        fprintf(stderr, "Erro ao alocar memoria.\n");
        exit(1);
    }

    no->elemento = restaurante;
    no->esq = NULL;
    no->dir = NULL;
    return no;
}

static No *inserir(No *raiz, Restaurante restaurante) {
    if (raiz == NULL) {
        return novoNo(restaurante);
    }

    int cmp = strcmp(restaurante.nome, raiz->elemento.nome);
    if (cmp < 0) {
        raiz->esq = inserir(raiz->esq, restaurante);
    } else if (cmp > 0) {
        raiz->dir = inserir(raiz->dir, restaurante);
    }

    return raiz;
}

static int pesquisar(No *raiz, const char *nome) {
    comparacoes++;
    if (raiz == NULL) {
        return 0;
    }

    int cmp = strcmp(nome, raiz->elemento.nome);
    if (cmp == 0) {
        return 1;
    } else if (cmp < 0) {
        printf(" esq");
        return pesquisar(raiz->esq, nome);
    } else {
        printf(" dir");
        return pesquisar(raiz->dir, nome);
    }
}

static void imprimirRestaurante(const Restaurante *restaurante) {
    printf("[%d ## %s ## %s ## %d ## %.1f ## [",
           restaurante->id,
           restaurante->nome,
           restaurante->cidade,
           restaurante->capacidade,
           restaurante->avaliacao);

    for (int i = 0; i < restaurante->quantidadeTipos; i++) {
        printf("%s", restaurante->tipos[i]);
        if (i + 1 < restaurante->quantidadeTipos) {
            printf(",");
        }
    }

    printf("] ## ");

    for (int i = 0; i < restaurante->faixaPreco; i++) {
        printf("$");
    }

    printf(" ## %02d:%02d-%02d:%02d ## %02d/%02d/%04d ## %s]\n",
           restaurante->abertura.hora,
           restaurante->abertura.minuto,
           restaurante->fechamento.hora,
           restaurante->fechamento.minuto,
           restaurante->dataAbertura.dia,
           restaurante->dataAbertura.mes,
           restaurante->dataAbertura.ano,
           restaurante->aberto ? "true" : "false");
}

static void caminharCentral(No *raiz) {
    if (raiz != NULL) {
        caminharCentral(raiz->esq);
        imprimirRestaurante(&raiz->elemento);
        caminharCentral(raiz->dir);
    }
}

static void liberarArvore(No *raiz) {
    if (raiz != NULL) {
        liberarArvore(raiz->esq);
        liberarArvore(raiz->dir);
        free(raiz);
    }
}

int main(void) {
    BaseRestaurantes base;
    No *raiz = NULL;
    char linha[MAX_LINE];
    clock_t inicio;
    clock_t fim;

    iniciarBase(&base);
    carregarCsv(&base);

    while (fgets(linha, sizeof(linha), stdin) != NULL) {
        removerQuebraLinha(linha);
        if (strcmp(linha, "-1") == 0) {
            break;
        }

        if (linha[0] != '\0') {
            Restaurante *restaurante = buscarPorId(&base, atoi(linha));
            if (restaurante != NULL) {
                raiz = inserir(raiz, *restaurante);
            }
        }
    }

    inicio = clock();
    while (fgets(linha, sizeof(linha), stdin) != NULL) {
        removerQuebraLinha(linha);
        if (strcmp(linha, "FIM") == 0) {
            break;
        }

        printf("raiz");
        printf(" %s\n", pesquisar(raiz, linha) ? "SIM" : "NAO");
    }
    fim = clock();

    caminharCentral(raiz);

    FILE *log = fopen(MATRICULA "_arvore_binaria.txt", "w");
    if (log != NULL) {
        fprintf(log, "%s\t%ld\t%.6f", MATRICULA, comparacoes, (double) (fim - inicio) / CLOCKS_PER_SEC);
        fclose(log);
    }

    liberarArvore(raiz);
    free(base.array);
    return 0;
}
