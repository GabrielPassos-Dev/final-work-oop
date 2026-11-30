package br.ufjf.dcc.oficina.androides;
import java.util.*;
public class Frota {
 private final List<Androide> lista=new ArrayList<>(); private int criados=0;
 public boolean adicionar(Androide a){if(lista.contains(a))return false;lista.add(a);criados++;return true;}
 public boolean remover(String nome){Androide a=buscar(nome);return a!=null&&lista.remove(a);}
 public Androide buscar(String n){for(Androide a:lista)if(a.nome().equalsIgnoreCase(n))return a;return null;}
 public List<Androide> todos(){return Collections.unmodifiableList(lista);}
 public int criados(){return criados;}
}
