package vip.bitcove.nexus.component;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import vip.bitcove.nexus.component.channel.ExChannel;

@Component
public class GaloisSystem {

    @Autowired(required = false)
    ExChannel channel;


}

