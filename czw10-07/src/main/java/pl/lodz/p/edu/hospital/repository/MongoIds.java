package pl.lodz.p.edu.hospital.repository;

import org.bson.types.ObjectId;

import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.UUID;

final class MongoIds {

    private static final int PREFIX = 0x4D4F4E47;

    private MongoIds() {
    }

    static UUID toUuid(ObjectId id) {
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putInt(PREFIX);
        buffer.put(id.toByteArray());
        buffer.flip();

        return new UUID(buffer.getLong(), buffer.getLong());
    }

    static Optional<ObjectId> toObjectId(UUID id) {
        if (id == null) {
            return Optional.empty();
        }

        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(id.getMostSignificantBits());
        buffer.putLong(id.getLeastSignificantBits());
        buffer.flip();

        if (buffer.getInt() != PREFIX) {
            return Optional.empty();
        }

        byte[] bytes = new byte[12];
        buffer.get(bytes);
        return Optional.of(new ObjectId(bytes));
    }
}