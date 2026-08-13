package br.com.renanmedeiros.helloworld.controller;

import br.com.renanmedeiros.helloworld.model.Produto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {
    private ArrayList<Produto> database;

    public ProdutoController() {
        database = new ArrayList<>(){{
            add(new Produto(1,"Notebook", 1200.00));
            add(new Produto(2,"Smartphone", 1000.00));
            add(new Produto(3,"Tablet", 800.00));
            add(new Produto(4,"TV", 1500.00));
            add(new Produto(5,"Mouse", 20.00));
            add(new Produto(6,"Teclado", 50.00));
        }};
    }

    @GetMapping
    public ResponseEntity<ArrayList<Produto>> getAll(){
        return ResponseEntity.ok(database);
    }

    @GetMapping("/sort")
    public ResponseEntity<List<Produto>> getAllSorted(@RequestParam(name="order", required = false) String order){
        if(order == null)
            return ResponseEntity.ok(database);
        else if(order.equals("asc"))
            return ResponseEntity.ok(database.stream().sorted(Comparator.comparing(Produto::getPreco)).toList());
        else if(order.equals("desc"))
            return ResponseEntity.ok(database.stream().sorted(Comparator.comparing(Produto::getPreco).reversed()).toList());
        else
            return ResponseEntity.badRequest().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> getById(@PathVariable("id") int id){
        Optional<Produto> prod = database.stream()
                .filter(p -> p.getId() == id)
                .findFirst();

        return prod.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Produto> add(@RequestBody Produto produto){
        database.add(produto);
        return ResponseEntity.ok(produto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Produto> update(@PathVariable int id, @RequestBody Produto produto){
        Optional<Produto> prod = database.stream()
                .filter(p -> p.getId() == id)
                .findFirst();

        if(prod.isPresent()){
            prod.get().setNome(produto.getNome());
            prod.get().setPreco(produto.getPreco());
            return ResponseEntity.ok(produto);
        }

        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") int id){
        database.removeIf(p -> p.getId() == id);

        return ResponseEntity.noContent().build();
    }
}
