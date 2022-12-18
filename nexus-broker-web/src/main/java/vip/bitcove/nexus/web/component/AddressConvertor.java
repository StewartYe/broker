package vip.bitcove.nexus.web.component;

import io.emeraldpay.polkaj.scale.ScaleCodecWriter;
import io.emeraldpay.polkaj.ss58.SS58Type;
import io.emeraldpay.polkaj.types.Address;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.output.ByteArrayOutputStream;
import org.bouncycastle.jcajce.provider.digest.Blake2b;
import vip.bitcove.nexus.component.crypto.schnorrkel.debuggor.utils.HexUtils;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;

import java.security.MessageDigest;

@Slf4j
public class AddressConvertor {

    public final static String convertEthAddressToSub(String ethaddress, int chainId) {
        try {
            if (chainId < 0 || chainId > 65535) {
                throw new RuntimeException("chainid  mut be in [0, 65535]");
            }
            byte[] chainidBytes = HexUtils.hexToBytes(String.format("0x%04x", chainId));
            MessageDigest digest = new Blake2b.Blake2b256();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ScaleCodecWriter writer = new ScaleCodecWriter(bos);
            writer.writeByteArray("-*-#fusotao#-*-".getBytes());
            writer.writeUint16(chainId);
            writer.writeAsList(HexUtils.hexToBytes(ethaddress));
            byte[] bb = bos.toByteArray();
            digest.update(bb);
            byte[] bs = digest.digest();
            Address address = new Address(SS58Type.Network.SUBSTRATE, bs);
            return address.toString();
        } catch (Exception e) {
            log.error("convert addr error", e);
            throw new CodeFormattedException(ErrorMsg.WALLET_ADDRESS_ERROR);
        }

    }
}
