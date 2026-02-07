package net.syfr.tinybedwars.api.throwables;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@ToString
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class BedWarsMapCreationException extends RuntimeException {

    String reason;

    public BedWarsMapCreationException(String reason) {
        super(reason);
        this.reason = reason;
    }

}
