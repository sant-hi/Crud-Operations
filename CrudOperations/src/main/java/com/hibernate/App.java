package com.hibernate;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;
import org.hibernate.service.ServiceRegistry;

public class App {

    private SessionFactory sessionFactory;
    private Session session;

    // ✅ Constructor sets up Hibernate (no XML)
    public App() {
        try {
            Configuration configuration = new Configuration();

            // Programmatic Hibernate Configuration
            configuration.setProperty("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver");
            configuration.setProperty("hibernate.connection.url", "jdbc:mysql://localhost:3306/hib_db");
            configuration.setProperty("hibernate.connection.username", "root");
            configuration.setProperty("hibernate.connection.password", "SPsh@578");
            configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");
            configuration.setProperty("hibernate.hbm2ddl.auto", "update");
            configuration.setProperty("hibernate.show_sql", "true");

            // Add annotated class
            configuration.addAnnotatedClass(Student.class);

            // Build session factory and session
            StandardServiceRegistryBuilder registryBuilder =
                    new StandardServiceRegistryBuilder().applySettings(configuration.getProperties());
            ServiceRegistry registry = registryBuilder.build();
            sessionFactory = configuration.buildSessionFactory(registry);
            session = sessionFactory.openSession();

            System.out.println("✅ Hibernate session established successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // CREATE
    public void insertStudent(Student s) {
        Transaction tx = session.beginTransaction();
        session.save(s);
        tx.commit();
        System.out.println("✅ Student inserted successfully!");
    }

    // READ ALL
    public void viewAllStudents() {
        Query<Student> query = session.createQuery("FROM Student", Student.class);
        List<Student> list = query.list();
        System.out.println("\n📜 Student List:");
        for (Student s : list) {
            System.out.println(s.getId() + " --- " + s.getName());
        }
    }

    // READ ONE
    public Student getStudent(int id) {
        Student s = session.get(Student.class, id);
        if (s != null)
            System.out.println("\n📘 Found: " + s.getId() + " --- " + s.getName());
        else
            System.out.println("\n❌ Student not found!");
        return s;
    }

    // UPDATE
    public void updateStudent(int id, String newName) {
        Transaction tx = session.beginTransaction();
        Student s = session.get(Student.class, id);
        if (s != null) {
            s.setName(newName);
            session.update(s);
            tx.commit();
            System.out.println("✏️ Updated successfully!");
        } else {
            System.out.println("❌ Student not found!");
            tx.rollback();
        }
    }

    // DELETE
    public void deleteStudent(int id) {
        Transaction tx = session.beginTransaction();
        Student s = session.get(Student.class, id);
        if (s != null) {
            session.delete(s);
            tx.commit();
            System.out.println("🗑️ Student deleted successfully!");
        } else {
            System.out.println("❌ Student not found!");
            tx.rollback();
        }
    }

    // CLOSE CONNECTION
    public void closeConnection() {
        session.close();
        sessionFactory.close();
        System.out.println("🔒 Hibernate session closed.");
    }

    // MAIN METHOD
    public static void main(String[] args) {
        App app = new App();  // Creates Hibernate connection inside constructor

        // CREATE
        app.insertStudent(new Student(1, "Laxman"));

        // READ ALL
        app.viewAllStudents();

        // READ ONE
        app.getStudent(1);

        // UPDATE
        app.updateStudent(1, "Rama");

        // DELETE
        app.deleteStudent(1);

        // CLOSE CONNECTION
        app.closeConnection();

        System.out.println("\n✅ All CRUD operations completed successfully!");
    }
}
