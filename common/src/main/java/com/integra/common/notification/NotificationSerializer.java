package com.integra.common.notification;

import com.integra.common.domain.model.Command;
import com.integra.common.serializer.AbstractSerializer;

public class NotificationSerializer extends AbstractSerializer {

    public NotificationSerializer(boolean isCompact) {
        this(false, isCompact);
    }

    public NotificationSerializer(boolean isPretty, boolean isCompact) {
        super(isPretty, isCompact);
    }

    public String serialize(Notification aNotification) {
        String serialization = this.gson().toJson(aNotification);

        return serialization;
    }

    public <T extends Notification> T deserialize(String aSerialization, final Class<T> aType) {
        T notification = this.gson().fromJson(aSerialization, aType);

        return notification;
    }

    public String serialize(Command command) {
        String aSerializedCommand = this.gson().toJson(command);
        return aSerializedCommand;
    }

}
