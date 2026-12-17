# Recognize the Automotive Link identity instead of TLS class names

The dev2 fix added a second 18.3 key-manager class to its exact-build mapping.
That repaired the observed connection but retained a brittle assumption:
renaming, splitting or wrapping the key manager would need another mapping.
The user requested a generic approach while retaining cross-version testing.

## Shared contract

Inspection of the retained decompilations for 17.6.663454, 18.2.664624 and both
18.3.665004 server implementations establishes the same public contract:
an `X509KeyManager` supplies an RSA server alias and certificate chain through
standard Java TLS methods. The authority public key is identical in all four
implementations. Its SHA-256 SPKI fingerprint is
`1fe3b1332b634aaeaa2eac59289a38dfd43475183b58bb88e6e48bab71f4ab56`.
No proprietary certificate, private key or decompiled implementation is copied
into this change. The existing module client certificate/key are unchanged.

## Generic recognition

`PhoneScreenTlsContext` selects the first effective X509 key manager, asks it
for its server alias, and checks a bounded, internally consistent certificate
chain. The leaf is a non-CA RSA certificate; the terminal certificate is a CA
with the recognized authority key. Adjacent issuer/subject identities and
cryptographic signatures must match. Class names, alias spelling and subject
name substrings are not identification rules. No private-key access is needed.

Pinning the authority public key also permits certificate reissuance with the
same key. This recognizes context identity; it is not a replacement PKIX peer
validator and does not add date-dependent validation of AA's own server identity.
Malformed, unsupported, unrelated and ambiguous effective-manager contexts
retain their original trust configuration.

The hook replaces only the effective X509 trust manager in a cloned array,
preserving other managers and null entries. The existing `PhoneScreenTrust`
continues accepting only the exact bundled client certificate and delegates
every other client, and all server-certificate validation, to the original
manager. Repeated initialization does not nest wrappers.

The TLS class-name fields are removed from every compatibility profile. Exact
APK-hash support gates and checked adapters for unrelated private APIs remain.
A new authority key or unsupported server-key algorithm requires review;
generic recognition does not certify arbitrary future Android Auto builds.

## Validation and release boundary

Synthetic public certificate fixtures exercise arbitrary manager/alias names,
authority reissuance, wrong authorities, forged/mismatched chains, missing or
unsupported providers, chain bounds and effective-manager selection. Synthetic
private keys stay outside Git. Existing client-pin rejection/delegation tests
remain required.

The generic implementation is version `0.3.0-dev3`, code 14. Runtime acceptance
must be recorded separately for each maintained Android Auto build; dev2's
earlier results are not automatically assigned to these new bytes. The shared
settings-row restoration fix and bounded root-command diagnostics are retained.
