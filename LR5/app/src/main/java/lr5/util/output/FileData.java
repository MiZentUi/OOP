package lr5.util.output;

import lombok.AllArgsConstructor;
import lr5.model.output.OutputData;

@AllArgsConstructor
public class FileData implements Output {
    private OutputData data;

    @Override
    public OutputData getData() {
        return data;
    }
}
