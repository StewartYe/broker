package io.emeraldpay.polkaj.scale;

import io.emeraldpay.polkaj.types.ByteData;

import java.util.function.Function;

public class ScaleExtract {

    public static <T> Function<byte[], T> fromBytesArray(ScaleReader<T> reader) {
        if (reader == null) {
            throw new NullPointerException("ScaleReader is null");
        }
        return (encoded) -> {
            ScaleCodecReader codec = new ScaleCodecReader(encoded);
            return codec.read(reader);
        };
    }

    public static <T> Function<ByteData, T> fromBytesData(ScaleReader<T> reader) {
        if (reader == null) {
            throw new NullPointerException("ScaleReader is null");
        }
        return (encoded) -> {
            ScaleCodecReader codec = new ScaleCodecReader(encoded.getBytes());
            return codec.read(reader);
        };
    }
}
