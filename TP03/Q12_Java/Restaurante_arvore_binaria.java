import java.io.*;
import java.util.*;

class DataQ12 {
  int ano, mes, dia;

  DataQ12(int ano, int mes, int dia) {
    this.ano = ano;
    this.mes = mes;
    this.dia = dia;
  }

  static DataQ12 parse(String s) {
    String[] p = s.split("-");
    return new DataQ12(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]));
  }

  String formatar() {
    return String.format(Locale.US, "%02d/%02d/%04d", dia, mes, ano);
  }
}

class HoraQ12 {
  int hora, minuto;

  HoraQ12(int hora, int minuto) {
    this.hora = hora;
    this.minuto = minuto;
  }

  static HoraQ12 parse(String s) {
    String[] p = s.split(":");
    return new HoraQ12(Integer.parseInt(p[0]), Integer.parseInt(p[1]));
  }

  String formatar() {
    return String.format(Locale.US, "%02d:%02d", hora, minuto);
  }
}

class RestauranteQ12 {
  int id, capacidade, faixaPreco;
  String nome, cidade;
  double avaliacao;
  String[] tipos;
  HoraQ12 abertura, fechamento;
  DataQ12 dataAbertura;
  boolean aberto;

  RestauranteQ12(
    int id,
    String nome,
    String cidade,
    int capacidade,
    double avaliacao,
    String[] tipos,
    int faixaPreco,
    HoraQ12 abertura,
    HoraQ12 fechamento,
    DataQ12 dataAbertura,
    boolean aberto
  ) {
    this.id = id;
    this.nome = nome;
    this.cidade = cidade;
    this.capacidade = capacidade;
    this.avaliacao = avaliacao;
    this.tipos = tipos;
    this.faixaPreco = faixaPreco;
    this.abertura = abertura;
    this.fechamento = fechamento;
    this.dataAbertura = dataAbertura;
    this.aberto = aberto;
  }

  static RestauranteQ12 parse(String s) {
    String[] c = s.split(",", -1);
    String[] h = c[7].split("-");
    return new RestauranteQ12(
      Integer.parseInt(c[0]),
      c[1],
      c[2],
      Integer.parseInt(c[3]),
      Double.parseDouble(c[4]),
      c[5].split(";"),
      c[6].length(),
      HoraQ12.parse(h[0]),
      HoraQ12.parse(h[1]),
      DataQ12.parse(c[8]),
      Boolean.parseBoolean(c[9])
    );
  }

  String formatar() {
    return String.format(
      Locale.US,
      "[%d ## %s ## %s ## %d ## %.1f ## [%s] ## %s ## %s-%s ## %s ## %b]",
      id,
      nome,
      cidade,
      capacidade,
      avaliacao,
      String.join(",", tipos),
      "$".repeat(faixaPreco),
      abertura.formatar(),
      fechamento.formatar(),
      dataAbertura.formatar(),
      aberto
    );
  }
}

class BaseQ12 {
  ArrayList<RestauranteQ12> restaurantes = new ArrayList<>();

  RestauranteQ12 buscarPorId(int id) {
    for (RestauranteQ12 restaurante : restaurantes) {
      if (restaurante.id == id) {
        return restaurante;
      }
    }
    return null;
  }

  static BaseQ12 carregar() {
    String[] caminhos = {
      "../restaurantes.csv",
      "restaurantes.csv",
      "./restaurantes.csv",
      "../../TP02/Q1_C/restaurantes.csv",
      "/tmp/restaurantes.csv"
    };
    IOException ultimoErro = null;

    for (String caminho : caminhos) {
      try (BufferedReader br = new BufferedReader(new FileReader(caminho))) {
        BaseQ12 base = new BaseQ12();
        String linha = br.readLine();
        while ((linha = br.readLine()) != null) {
          base.restaurantes.add(RestauranteQ12.parse(linha));
        }
        return base;
      } catch (IOException e) {
        ultimoErro = e;
      }
    }

    throw new RuntimeException("Nao foi possivel abrir o arquivo restaurantes.csv", ultimoErro);
  }
}

class NoQ12 {
  RestauranteQ12 elemento;
  NoQ12 esq, dir;

  NoQ12(RestauranteQ12 elemento) {
    this.elemento = elemento;
  }
}

class ArvoreBinariaQ12 {
  NoQ12 raiz;
  long comparacoes;

  void inserir(RestauranteQ12 restaurante) {
    raiz = inserir(restaurante, raiz);
  }

  private NoQ12 inserir(RestauranteQ12 restaurante, NoQ12 no) {
    if (no == null) {
      return new NoQ12(restaurante);
    }

    int cmp = restaurante.nome.compareTo(no.elemento.nome);
    if (cmp < 0) {
      no.esq = inserir(restaurante, no.esq);
    } else if (cmp > 0) {
      no.dir = inserir(restaurante, no.dir);
    }

    return no;
  }

  boolean pesquisar(String nome, StringBuilder caminho) {
    caminho.append("raiz");
    return pesquisar(nome, raiz, caminho);
  }

  private boolean pesquisar(String nome, NoQ12 no, StringBuilder caminho) {
    comparacoes++;
    if (no == null) {
      return false;
    }

    int cmp = nome.compareTo(no.elemento.nome);
    if (cmp == 0) {
      return true;
    } else if (cmp < 0) {
      caminho.append(" esq");
      return pesquisar(nome, no.esq, caminho);
    } else {
      caminho.append(" dir");
      return pesquisar(nome, no.dir, caminho);
    }
  }

  void mostrarEmOrdem() {
    mostrarEmOrdem(raiz);
  }

  private void mostrarEmOrdem(NoQ12 no) {
    if (no != null) {
      mostrarEmOrdem(no.esq);
      System.out.println(no.elemento.formatar());
      mostrarEmOrdem(no.dir);
    }
  }
}

public class Restaurante_arvore_binaria {
  private static final String MATRICULA = "844545";

  public static void main(String[] args) throws Exception {
    Locale.setDefault(Locale.US);
    BaseQ12 base = BaseQ12.carregar();
    ArvoreBinariaQ12 arvore = new ArvoreBinariaQ12();
    Scanner scanner = new Scanner(System.in);

    while (scanner.hasNextLine()) {
      String linha = scanner.nextLine();
      if (linha.equals("-1")) {
        break;
      }
      if (!linha.isEmpty()) {
        RestauranteQ12 restaurante = base.buscarPorId(Integer.parseInt(linha));
        if (restaurante != null) {
          arvore.inserir(restaurante);
        }
      }
    }

    long inicio = System.nanoTime();
    while (scanner.hasNextLine()) {
      String nome = scanner.nextLine();
      if (nome.equals("FIM")) {
        break;
      }
      StringBuilder caminho = new StringBuilder();
      boolean encontrado = arvore.pesquisar(nome, caminho);
      System.out.println(caminho + " " + (encontrado ? "SIM" : "NAO"));
    }
    long fim = System.nanoTime();

    arvore.mostrarEmOrdem();

    try (PrintWriter pw = new PrintWriter(new FileWriter(MATRICULA + "_arvore_binaria.txt"))) {
      pw.printf(Locale.US, "%s\t%d\t%.6f", MATRICULA, arvore.comparacoes, (fim - inicio) / 1e9);
    }

    scanner.close();
  }
}
