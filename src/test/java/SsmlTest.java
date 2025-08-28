import com.speechify.Ssml.Ssml;
import org.junit.jupiter.api.Test;

public class SsmlTest {
    @Test
    void example() {
        Ssml.SSMLText text = new Ssml.SSMLText("hello");
        assert Ssml.ssmlNodeToText(text).equals("hello");
    }
}
