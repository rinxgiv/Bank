package people.factories;

import com.google.inject.Singleton;
import people.Owner;

import java.util.UUID;

@Singleton
public class OwnerFactory {

    public Owner createOwner(String name, String lastname) {
        String uuid = UUID.randomUUID().toString();

        return new Owner(uuid, name, lastname);
    }
}
