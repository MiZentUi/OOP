package lr5.util.output;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public abstract class OutputDecorator implements Output {
    protected Output output;
}
