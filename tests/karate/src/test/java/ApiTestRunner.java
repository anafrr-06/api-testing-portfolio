import com.intuit.karate.Results;
import com.intuit.karate.Runner;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class ApiTestRunner {

    @Test
    void testAll() {
        Results results = Runner.path("classpath:")
                .outputCucumberJson(true)
                .outputHtmlReport(true)
                .parallel(5);
        assertEquals(0, results.getFailCount(), results.getErrorMessages());
    }

    @Test
    void testSmoke() {
        Results results = Runner.path("classpath:")
                .tags("@smoke")
                .outputCucumberJson(true)
                .outputHtmlReport(true)
                .parallel(5);
        assertEquals(0, results.getFailCount(), results.getErrorMessages());
    }

    @Test
    void testAuth() {
        Results results = Runner.path("classpath:auth.feature")
                .outputCucumberJson(true)
                .outputHtmlReport(true)
                .parallel(1);
        assertEquals(0, results.getFailCount(), results.getErrorMessages());
    }

    @Test
    void testUsers() {
        Results results = Runner.path("classpath:users.feature")
                .outputCucumberJson(true)
                .outputHtmlReport(true)
                .parallel(1);
        assertEquals(0, results.getFailCount(), results.getErrorMessages());
    }

    @Test
    void testProducts() {
        Results results = Runner.path("classpath:products.feature")
                .outputCucumberJson(true)
                .outputHtmlReport(true)
                .parallel(1);
        assertEquals(0, results.getFailCount(), results.getErrorMessages());
    }

    @Test
    void testOrders() {
        Results results = Runner.path("classpath:orders.feature")
                .outputCucumberJson(true)
                .outputHtmlReport(true)
                .parallel(1);
        assertEquals(0, results.getFailCount(), results.getErrorMessages());
    }
}
