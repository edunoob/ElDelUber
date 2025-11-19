package ElDelUber;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        int totalTests = 8;
        int passedTests = 0;
        List<String> failedTests = new ArrayList<>();

        System.out.println("========== 🧪 TEST AUTOMÁTICOS CRUD PRODUCT (HIBERNATE) ==========");

        try {

            // ======================
            // 1️⃣ Crear producto válido
            // ======================
            System.out.println("\n🟢 Test 1: Crear producto válido");
            if (!askContinue()) return;

            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                Transaction tx = session.beginTransaction();
                Product p1 = new Product("Guitarra Fender", 699.99, 5, "Instrumentos", "Guitarra eléctrica Fender Stratocaster");
                session.persist(p1);
                tx.commit();
                System.out.println("✅ Producto añadido correctamente con ID: " + p1.getId());
                passedTests++;
            } catch (Exception e) {
                failedTests.add("1 / Crear producto válido");
            }

            // ======================
            // 2️⃣ Obtener producto por ID
            // ======================
            System.out.println("\n🟢 Test 2: Obtener producto por ID (1)");
            if (!askContinue()) return;

            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                Product fetched = session.get(Product.class, 1);
                if (fetched != null) {
                    System.out.println("✅ Producto obtenido: " + fetched);
                    passedTests++;
                } else {
                    failedTests.add("2 / Obtener producto por ID");
                }
            }

            // ======================
            // 3️⃣ Listar todos los productos
            // ======================
            System.out.println("\n🟢 Test 3: Listar todos los productos");
            if (!askContinue()) return;

            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                List<Product> all = session.createQuery("from Product", Product.class).list();
                if (!all.isEmpty()) {
                    all.forEach(System.out::println);
                    passedTests++;
                } else {
                    failedTests.add("3 / Listar productos");
                }
            }

            // ======================
            // 4️⃣ Actualizar producto
            // ======================
            System.out.println("\n🟢 Test 4: Actualizar producto (ID 1)");
            if (!askContinue()) return;

            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                Product fetched = session.get(Product.class, 1);
                if (fetched != null) {
                    Transaction tx = session.beginTransaction();
                    fetched.setPrice(749.99);
                    fetched.setStock(7);
                    session.merge(fetched);
                    tx.commit();
                    passedTests++;
                } else {
                    failedTests.add("4 / Actualizar producto");
                }
            }

            // ======================
            // 5️⃣ Borrar producto
            // ======================
            System.out.println("\n🟢 Test 5: Borrar producto (ID 1)");
            if (!askContinue()) return;

            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                Product fetched = session.get(Product.class, 1);
                if (fetched != null) {
                    Transaction tx = session.beginTransaction();
                    session.remove(fetched);
                    tx.commit();
                    passedTests++;
                } else {
                    failedTests.add("5 / Borrar producto");
                }
            }

            // ======================
            // 6️⃣ Campos demasiado largos
            // ======================
            System.out.println("\n🔴 Test 6: Texto demasiado largo");
            if (!askContinue()) return;

            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                String longText = "X".repeat(400);
                Product pError6 = new Product(longText, 999.99, 10, "Instrumentos", longText);
                Transaction tx = session.beginTransaction();
                session.persist(pError6);
                tx.commit();
                failedTests.add("6 / Texto demasiado largo");
            } catch (Exception e) {
                System.out.println("✅ Excepción capturada correctamente");
                passedTests++;
            }

            // ======================
            // 7️⃣ Cerrar SessionFactory
            // ======================
            System.out.println("\n🟢 Test 7: Comprobar cierre de Hibernate");
            if (!askContinue()) return;

            try {
                HibernateUtil.shutdown();
                System.out.println("✅ SessionFactory cerrado correctamente.");
                passedTests++;
            } catch (Exception e) {
                failedTests.add("7 / Shutdown Hibernate");
            }

            // ======================
            // 8️⃣ Precio negativo
            // ======================
            System.out.println("\n🔴 Test 8: Precio negativo");
            if (!askContinue()) return;

            try {
                double precio = -10.0;
                if (precio < 0)
                    throw new NegativeNumberException("precio");

                failedTests.add("8 / Precio negativo no detectado");
            } catch (NegativeNumberException e) {
                System.out.println("✅ Excepción personalizada capturada");
                passedTests++;
            }

            // ======================
            // RESUMEN
            // ======================
            double porcentaje = (passedTests * 100.0 / totalTests);

            System.out.println("\n========= RESULTADOS =========");
            System.out.println("✔ Pasados: " + passedTests);
            System.out.println("❌ Fallidos: " + failedTests.size());
            failedTests.forEach(f -> System.out.println(" - " + f));

            System.out.println("\n========== 🧍 MODO MANUAL ==========");
            manualMode();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean askContinue() {
        System.out.print("\n¿Continuar? (s/n): ");
        return scanner.nextLine().trim().equalsIgnoreCase("s");
    }

    // ======================
    // CRUD MANUAL CON HIBERNATE
    // ======================
    private static void manualMode() {

        while (true) {
            System.out.println("\n1. Añadir producto");
            System.out.println("2. Listar productos");
            System.out.println("3. Buscar por ID");
            System.out.println("4. Actualizar producto");
            System.out.println("5. Eliminar producto");
            System.out.println("6. Salir");
            System.out.print("Opción: ");

            String option = scanner.nextLine();

            try (Session session = HibernateUtil.getSessionFactory().openSession()) {

                switch (option) {
                    case "1":
                        System.out.print("Nombre: ");
                        String name = scanner.nextLine();

                        System.out.print("Precio: ");
                        double price = Double.parseDouble(scanner.nextLine());
                        if (price < 0) throw new NegativeNumberException("precio");

                        System.out.print("Stock: ");
                        int stock = Integer.parseInt(scanner.nextLine());
                        if (stock < 0) throw new NegativeNumberException("stock");

                        System.out.print("Categoría: ");
                        String category = scanner.nextLine();

                        System.out.print("Descripción: ");
                        String description = scanner.nextLine();

                        Transaction txAdd = session.beginTransaction();
                        session.persist(new Product(name, price, stock, category, description));
                        txAdd.commit();

                        System.out.println("Producto añadido.");
                        break;

                    case "2":
                        List<Product> all = session.createQuery("from Product", Product.class).list();
                        all.forEach(System.out::println);
                        break;

                    case "3":
                        System.out.print("ID: ");
                        Product p = session.get(Product.class, Integer.parseInt(scanner.nextLine()));
                        System.out.println(p != null ? p : "No existe");
                        break;

                    case "4":
                        System.out.print("ID a actualizar: ");
                        int idUp = Integer.parseInt(scanner.nextLine());
                        Product pu = session.get(Product.class, idUp);
                        if (pu == null) {
                            System.out.println("No existe");
                            break;
                        }
                        System.out.print("Nuevo precio: ");
                        double np = Double.parseDouble(scanner.nextLine());
                        if (np < 0) throw new NegativeNumberException("precio");

                        System.out.print("Nuevo stock: ");
                        int ns = Integer.parseInt(scanner.nextLine());
                        if (ns < 0) throw new NegativeNumberException("stock");

                        Transaction txUp = session.beginTransaction();
                        pu.setPrice(np);
                        pu.setStock(ns);
                        session.merge(pu);
                        txUp.commit();
                        System.out.println("Actualizado.");
                        break;

                    case "5":
                        System.out.print("ID a eliminar: ");
                        int idDel = Integer.parseInt(scanner.nextLine());
                        Product pd = session.get(Product.class, idDel);
                        if (pd != null) {
                            Transaction txDel = session.beginTransaction();
                            session.remove(pd);
                            txDel.commit();
                            System.out.println("Eliminado.");
                        } else System.out.println("No existe.");
                        break;

                    case "6":
                        return;

                    default:
                        System.out.println("Opción incorrecta");
                }

            } catch (Exception e) {
                System.out.println("⚠ Error: " + e.getMessage());
            }
        }
    }
}