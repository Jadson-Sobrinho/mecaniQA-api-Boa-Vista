package br.com.mecaniQA.api;

import br.com.mecaniQA.api.exception.GlobalExceptionHandler;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica as regras de arquitetura da OAT 4 (migração para Spring Data JPA).
 */
class Oat4ArchitectureTest {

    private static final Path BASE = Path.of("src/main/java/br/com/mecaniQA/api");
    private static final String PACOTE = "br.com.mecaniQA.api.";

    private static List<Path> javaFiles(Path dir) throws Exception {
        try (var files = Files.walk(dir)) {
            return files.filter(p -> p.toString().endsWith(".java")).toList();
        }
    }

    private static List<Class<?>> classesDo(String subpacote) throws Exception {
        return javaFiles(BASE.resolve(subpacote)).stream().<Class<?>>map(path -> {
            String nome = path.getFileName().toString().replace(".java", "");
            try {
                return Class.forName(PACOTE + subpacote + "." + nome);
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException(e);
            }
        }).toList();
    }

    @Test
    void naoExisteMaisJdbcManualNemSingleton() throws Exception {
        // Os nomes da API JDBC são montados por partes de propósito: assim, uma busca textual
        // por esses nomes no repositório não acusa este próprio teste como resquício de JDBC.
        String[] proibidos = {
                "java." + "sql", "javax." + "sql", "Connec" + "tion", "Prepared" + "Statement",
                "Result" + "Set", "Driver" + "Manager", "Jdbc" + "Template", "get" + "Instance(",
                "execute" + "Query", "execute" + "Update"
        };
        for (Path path : javaFiles(BASE)) {
            String codigo = Files.readString(path);
            for (String token : proibidos) {
                assertFalse(codigo.contains(token), path + " ainda contém " + token);
            }
        }
        assertFalse(Files.exists(BASE.resolve("repository/Repository.java")),
                "A interface manual Repository<T, ID> deve ser removida");
        assertFalse(Files.exists(BASE.resolve("repository/JdbcSupport.java")));
        assertFalse(Files.exists(BASE.resolve("config/ConnectionFactory.java")));
    }

    @Test
    void naoHaInstanciacaoManualDeBeans() throws Exception {
        for (Path path : javaFiles(BASE)) {
            String codigo = Files.readString(path);
            assertFalse(codigo.matches("(?s).*new \\w+(Repository|Service|Mapper|Validacao)\\(.*"),
                    path + " instancia um bean manualmente com new");
        }
    }

    @Test
    void repositoriosSaoInterfacesSpringData() throws Exception {
        List<Class<?>> repositorios = classesDo("repository");
        assertEquals(4, repositorios.size());
        for (Class<?> tipo : repositorios) {
            assertTrue(tipo.isInterface(), tipo.getSimpleName() + " deve ser interface");
            assertTrue(JpaRepository.class.isAssignableFrom(tipo), tipo.getSimpleName() + " deve estender JpaRepository");
            assertTrue(tipo.isAnnotationPresent(Repository.class), tipo.getSimpleName() + " deve ter @Repository");
        }
    }

    @Test
    void entidadesSaoJpaComConstrutorPadrao() throws Exception {
        for (String nome : new String[]{"Peca", "Servico", "PedidoPecas", "ItemPedidoPeca", "OrdemServico"}) {
            Class<?> tipo = Class.forName(PACOTE + "model." + nome);
            assertTrue(tipo.isAnnotationPresent(Entity.class), nome + " deve ter @Entity");
            Constructor<?> padrao = tipo.getDeclaredConstructor();
            assertFalse(Modifier.isPrivate(padrao.getModifiers()), nome + " precisa de construtor padrão public/protected");
        }
    }

    @Test
    void beansSaoGerenciadosPorAnnotationsComInjecaoPorConstrutor() throws Exception {
        for (Class<?> tipo : classesDo("service")) {
            boolean anotada = tipo.isAnnotationPresent(Service.class) || tipo.isAnnotationPresent(Component.class);
            assertTrue(anotada, tipo.getSimpleName() + " deve ser @Service/@Component");
        }
        for (Class<?> tipo : classesDo("mapper")) {
            assertTrue(tipo.isAnnotationPresent(Component.class), tipo.getSimpleName() + " deve ser @Component");
        }
        for (Class<?> tipo : classesDo("controller")) {
            assertTrue(tipo.isAnnotationPresent(RestController.class), tipo.getSimpleName() + " deve ser @RestController");
            Constructor<?>[] construtores = tipo.getDeclaredConstructors();
            assertEquals(1, construtores.length);
            assertEquals(1, construtores[0].getParameterCount(), tipo.getSimpleName() + " deve receber o Service pelo construtor");
        }
    }

    @Test
    void controllersNaoTemTryCatchNemAcessamRepositorios() throws Exception {
        for (Path path : javaFiles(BASE.resolve("controller"))) {
            String codigo = Files.readString(path);
            assertFalse(codigo.contains("try {") || codigo.contains("catch ("), path + " não deve ter try/catch");
            assertFalse(codigo.contains("api.repository"), path + " deve falar apenas com Services");
        }
        for (Path path : javaFiles(BASE.resolve("mapper"))) {
            assertFalse(Files.readString(path).contains("api.repository"), path.toString());
        }
        assertTrue(GlobalExceptionHandler.class.isAnnotationPresent(RestControllerAdvice.class));
    }
}
