import java.io.*;
import java.util.*;

class DataQ6 { int ano, mes, dia; DataQ6(int a,int m,int d){ano=a;mes=m;dia=d;} static DataQ6 parse(String s){String[] p=s.split("-");return new DataQ6(Integer.parseInt(p[0]),Integer.parseInt(p[1]),Integer.parseInt(p[2]));} String fmt(){return String.format(Locale.US,"%02d/%02d/%04d",dia,mes,ano);} }
class HoraQ6 { int h,m; HoraQ6(int h,int m){this.h=h;this.m=m;} static HoraQ6 parse(String s){String[] p=s.split(":");return new HoraQ6(Integer.parseInt(p[0]),Integer.parseInt(p[1]));} String fmt(){return String.format(Locale.US,"%02d:%02d",h,m);} }
class RestauranteQ6 {
  int id, capacidade, faixaPreco; String nome, cidade; double avaliacao; String[] tipos; HoraQ6 abertura, fechamento; DataQ6 data; boolean aberto;
  RestauranteQ6(int id,String nome,String cidade,int capacidade,double avaliacao,String[] tipos,int faixaPreco,HoraQ6 abertura,HoraQ6 fechamento,DataQ6 data,boolean aberto){this.id=id;this.nome=nome;this.cidade=cidade;this.capacidade=capacidade;this.avaliacao=avaliacao;this.tipos=tipos;this.faixaPreco=faixaPreco;this.abertura=abertura;this.fechamento=fechamento;this.data=data;this.aberto=aberto;}
  static RestauranteQ6 parse(String s){String[] c=s.split(",",-1);String[] h=c[7].split("-");return new RestauranteQ6(Integer.parseInt(c[0]),c[1],c[2],Integer.parseInt(c[3]),Double.parseDouble(c[4]),c[5].split(";"),c[6].length(),HoraQ6.parse(h[0]),HoraQ6.parse(h[1]),DataQ6.parse(c[8]),Boolean.parseBoolean(c[9]));}
  String fmt(){return String.format(Locale.US,"[%d ## %s ## %s ## %d ## %.1f ## [%s] ## %s ## %s-%s ## %s ## %b]",id,nome,cidade,capacidade,avaliacao,String.join(",",tipos),"$".repeat(faixaPreco),abertura.fmt(),fechamento.fmt(),data.fmt(),aberto);}
}
class BaseQ6 {
  ArrayList<RestauranteQ6> itens = new ArrayList<>();
  RestauranteQ6 buscar(int id){for(RestauranteQ6 r:itens) if(r.id==id) return r; return null;}
  static BaseQ6 carregar(){String[] ps={"../restaurantes.csv","restaurantes.csv","./restaurantes.csv","../../TP02/Q1_C/restaurantes.csv","/tmp/restaurantes.csv"}; IOException last=null; for(String p:ps){try(BufferedReader br=new BufferedReader(new FileReader(p))){BaseQ6 b=new BaseQ6(); br.readLine(); String l; while((l=br.readLine())!=null)b.itens.add(RestauranteQ6.parse(l)); return b;}catch(IOException e){last=e;}} throw new RuntimeException("Nao foi possivel abrir o arquivo restaurantes.csv", last);}
}
class CelQ6{RestauranteQ6 r;CelQ6 prox;CelQ6(RestauranteQ6 r,CelQ6 p){this.r=r;prox=p;}}class PilhaQ6{CelQ6 topo;void empilhar(RestauranteQ6 r){topo=new CelQ6(r,topo);}RestauranteQ6 desempilhar(){RestauranteQ6 r=topo.r;topo=topo.prox;return r;}void mostrar(){for(CelQ6 c=topo;c!=null;c=c.prox)System.out.println(c.r.fmt());}}
public class Restaurante_pilha_flexivel{public static void main(String[]args){Locale.setDefault(Locale.US);BaseQ6 b=BaseQ6.carregar();PilhaQ6 p=new PilhaQ6();Scanner sc=new Scanner(System.in);while(sc.hasNextLine()){String l=sc.nextLine();if(l.equals("-1"))break;if(!l.isEmpty()){RestauranteQ6 r=b.buscar(Integer.parseInt(l));if(r!=null)p.empilhar(r);}}int q=Integer.parseInt(sc.nextLine());for(int i=0;i<q;i++){String[] s=sc.nextLine().split(" ");if(s[0].equals("I")){RestauranteQ6 r=b.buscar(Integer.parseInt(s[1]));if(r!=null)p.empilhar(r);}else if(s[0].equals("R"))System.out.println("(R)"+p.desempilhar().nome);}p.mostrar();}}
