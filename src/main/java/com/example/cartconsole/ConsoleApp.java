package com.example.cartconsole;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Scanner;

@Component
public class ConsoleApp implements CommandLineRunner {

    private final ApplicationContext ctx;
    private final ProductRepository repo;

    public ConsoleApp(ApplicationContext ctx, ProductRepository repo) {
        this.ctx = ctx;
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        Scanner sc = new Scanner(System.in);
        Cart cart = ctx.getBean(Cart.class); // новий кошик при старті
        System.out.println("\n=== Simple Shop Cart ===");
        help();

        while (true) {
            System.out.print("\n> ");
            String cmd = sc.next();

            switch (cmd.toLowerCase()) {
                case "help" -> help();
                case "list" -> repo.findAll().forEach(System.out::println);

                case "add" -> {
                    long id = sc.nextLong();
                    if (repo.findById(id).isPresent()) {
                        cart.add(id);
                        System.out.println("Added product id=" + id);
                    } else System.out.println("No product with id=" + id);
                }

                case "rm" -> {
                    long id = sc.nextLong();
                    cart.removeOne(id);
                    System.out.println("Removed one of id=" + id);
                }

                case "rmall" -> {
                    long id = sc.nextLong();
                    cart.removeAllOf(id);
                    System.out.println("Removed all of id=" + id);
                }

                case "show" -> {
                    if (cart.isEmpty()) { System.out.println("(cart is empty)"); break; }
                    System.out.println("Cart:");
                    cart.getItems().forEach((id, qty) ->
                            System.out.println("  " + repo.findById(id).orElse(new Product(id,"<deleted>", BigDecimal.ZERO)) + " x" + qty)
                    );
                    System.out.println("Total: " + cart.total(repo));
                }

                case "newcart" -> {
                    cart = ctx.getBean(Cart.class); // отримуємо новий бін (prototype)
                    System.out.println("Started a NEW cart.");
                }

                // CRUD над товарами (опційно керувати репозиторієм з консолі)
                case "create" -> {
                    String name = sc.next();
                    BigDecimal price = sc.nextBigDecimal();
                    var p = repo.save(new Product(null, name, price));
                    System.out.println("Created: " + p);
                }
                case "update" -> {
                    long id = sc.nextLong();
                    String name = sc.next();
                    BigDecimal price = sc.nextBigDecimal();
                    var res = repo.update(id, new Product(id, name, price));
                    System.out.println(res.map(p -> "Updated: " + p).orElse("No product with id=" + id));
                }
                case "delete" -> {
                    long id = sc.nextLong();
                    System.out.println(repo.deleteById(id) ? "Deleted id=" + id : "No product with id=" + id);
                }

                case "exit" -> {
                    System.out.println("Bye!");
                    return;
                }

                default -> System.out.println("Unknown command. Type 'help'.");
            }
        }
    }

    private void help() {
        System.out.println("""
      Commands:
        help                 — довідка
        list                 — показати товари
        add <id>             — додати товар до кошика
        rm <id>              — видалити один екз. товару з кошика
        rmall <id>           — видалити всі екземпляри товару з кошика
        show                 — показати кошик та суму
        newcart              — почати новий кошик (новий prototype-бін)
        create <name> <price> — створити товар (CRUD)
        update <id> <name> <price> — оновити товар (CRUD)
        delete <id>          — видалити товар (CRUD)
        exit                 — вихід
      """);
    }
}