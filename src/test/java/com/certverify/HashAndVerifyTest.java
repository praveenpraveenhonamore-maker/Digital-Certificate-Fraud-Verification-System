package com.certverify;

import static org.junit.Assert.*;

import com.certverify.model.Cert;
import com.certverify.service.VerificationDecider;
import com.certverify.util.FileTypes;
import com.certverify.util.HashUtil;
import org.junit.Test;

public class HashAndVerifyTest {
    private static Cert cert(String id, String status) { Cert c = new Cert(); c.setCertificateId(id); c.setStatus(status); return c; }

    @Test public void sha256KnownVector() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", HashUtil.sha256("abc".getBytes()));
    }
    @Test public void oneChangedByteChangesHash() { assertNotEquals(HashUtil.sha256("cert A".getBytes()), HashUtil.sha256("cert B".getBytes())); }
    @Test public void valid() { assertEquals("VALID", VerificationDecider.decide(cert("C1", "ACTIVE"), null).getResult()); }
    @Test public void validWhenIdAgrees() { assertEquals("VALID", VerificationDecider.decide(cert("C1", "ACTIVE"), cert("C1", "ACTIVE")).getResult()); }
    @Test public void revoked() { assertEquals("REVOKED", VerificationDecider.decide(cert("C1", "REVOKED"), null).getResult()); }
    @Test public void tamperedWhenIdExistsButHashDiffers() {
        VerificationDecider.Outcome o = VerificationDecider.decide(null, cert("C1", "ACTIVE"));
        assertEquals("TAMPERED", o.getResult()); assertTrue(o.getMessage().contains("not proof of fraud"));
    }
    @Test public void tamperedWhenHashBelongsToOtherId() { assertEquals("TAMPERED", VerificationDecider.decide(cert("C2", "ACTIVE"), cert("C1", "ACTIVE")).getResult()); }
    @Test public void notFound() { assertEquals("NOT_FOUND", VerificationDecider.decide(null, null).getResult()); }
    @Test public void fileTypeFromMagicBytes() {
        assertEquals("pdf", FileTypes.detect("%PDF-1.7 ....".getBytes()));
        assertEquals("png", FileTypes.detect(new byte[] { (byte) 0x89, 'P', 'N', 'G', 0x0d, 0x0a, 0x1a, 0x0a, 0 }));
        assertEquals("jpg", FileTypes.detect(new byte[] { (byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xe0, 0, 0, 0, 0 }));
        assertNull(FileTypes.detect("MZ fake.pdf executable".getBytes()));
    }
}
