import java.io.*;
import java.util.*;

class DataQ1 { int ano, mes, dia; DataQ1(int a,int m,int d){ano=a;mes=m;dia=d;} static DataQ1 parse(String s){String[] p=s.split("-");return new DataQ1(Integer.parseInt(p[0]),Integer.parseInt(p[1]),Integer.parseInt(p[2]));} String fmt(){return String.format(Locale.US,"%02d/%02d/%04d",dia,mes,ano);} }
class HoraQ1 { int h,m; HoraQ1(int h,int m){this.h=h;this.m=m;} static HoraQ1 parse(String s){String[] p=s.split(":");return new HoraQ1(Integer.parseInt(p[0]),Integer.parseInt(p[1]));} String fmt(){return String.format(Locale.US,"%02d:%02d",h,m);} }
class RestauranteQ1 {
  int id, capacidade, faixaPreco; String nome, cidade; double avaliacao; String[] tipos; HoraQ1 abertura, fechamento; DataQ1 data; boolean aberto;
  RestauranteQ1(int id,String nome,String cidade,int capacidade,double avaliacao,String[] tipos,int faixaPreco,HoraQ1 abertura,HoraQ1 fechamento,DataQ1 data,boolean aberto){this.id=id;this.nome=nome;this.cidade=cidade;this.capacidade=capacidade;this.avaliacao=avaliacao;this.tipos=tipos;this.faixaPreco=faixaPreco;this.abertura=abertura;this.fechamento=fechamento;this.data=data;this.aberto=aberto;}
  static RestauranteQ1 parse(String s){String[] c=s.split(",",-1);String[] h=c[7].split("-");return new RestauranteQ1(Integer.parseInt(c[0]),c[1],c[2],Integer.parseInt(c[3]),Double.parseDouble(c[4]),c[5].split(";"),c[6].length(),HoraQ1.parse(h[0]),HoraQ1.parse(h[1]),DataQ1.parse(c[8]),Boolean.parseBoolean(c[9]));}
  String fmt(){return String.format(Locale.US,"[%d ## %s ## %s ## %d ## %.1f ## [%s] ## %s ## %s-%s ## %s ## %b]",id,nome,cidade,capacidade,avaliacao,String.join(",",tipos),"$".repeat(faixaPreco),abertura.fmt(),fechamento.fmt(),data.fmt(),aberto);}
}
class BaseQ1 {
  ArrayList<RestauranteQ1> itens = new ArrayList<>();
  RestauranteQ1 buscar(int id){for(RestauranteQ1 r:itens) if(r.id==id) return r; return null;}
  static BaseQ1 carregar(){String[] ps={"../restaurantes.csv","restaurantes.csv","./restaurantes.csv","../../TP02/Q1_C/restaurantes.csv","/tmp/restaurantes.csv"}; IOException last=null; for(String p:ps){try(BufferedReader br=new BufferedReader(new FileReader(p))){BaseQ1 b=new BaseQ1(); br.readLine(); String l; while((l=br.readLine())!=null)b.itens.add(RestauranteQ1.parse(l)); return b;}catch(IOException e){last=e;}} throw new RuntimeException("Nao foi possivel abrir o arquivo restaurantes.csv", last);}
}
class ListaQ1{RestauranteQ1[] a=new RestauranteQ1[512];int n=0;long cmp=0,mov=0;void add(RestauranteQ1 r){if(n==a.length)a=Arrays.copyOf(a,a.length*2);a[n++]=r;}int comparar(RestauranteQ1 x,RestauranteQ1 y){cmp++;return x.nome.compareTo(y.nome);}void swap(int i,int j){RestauranteQ1 t=a[i];a[i]=a[j];a[j]=t;mov+=3;}void selecaoParcial(){int k=Math.min(10,n);for(int i=0;i<k;i++){int m=i;for(int j=i+1;j<n;j++)if(comparar(a[j],a[m])<0)m=j;if(m!=i)swap(i,m);}}}
public class Restaurante_selecao_parcial{static final String MAT="844545";public static void main(String[]args)throws Exception{Locale.setDefault(Locale.US);BaseQ1 b=BaseQ1.carregar();ListaQ1 l=new ListaQ1();Scanner sc=new Scanner(System.in);while(sc.hasNextInt()){int id=sc.nextInt();if(id==-1)break;RestauranteQ1 r=b.buscar(id);if(r!=null)l.add(r);}long ini=System.nanoTime();l.selecaoParcial();long fim=System.nanoTime();for(int i=0;i<l.n;i++)System.out.println(l.a[i].fmt());try(PrintWriter pw=new PrintWriter(new FileWriter(MAT+"_selecao_parcial.txt"))){pw.printf(Locale.US,"%s\t%d\t%d\t%.6f",MAT,l.cmp,l.mov,(fim-ini)/1e9);}}}
