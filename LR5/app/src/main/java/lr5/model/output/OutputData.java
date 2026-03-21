package lr5.model.output;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class OutputData {
    private OutputType type;
    private String filename;
    private byte[] bytes;
}
