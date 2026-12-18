package net.n2oapp.framework.sandbox.templates;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class FileCheckerResponse {
    @JsonProperty
    private boolean success;
    @JsonProperty
    private List<String> errors;
}
