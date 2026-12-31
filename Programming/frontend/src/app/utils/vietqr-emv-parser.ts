/*
 * SOLID:
 *   - SRP: Conforms. Only decodes and validates EMVCo / NAPAS 247 VietQR TLV payloads and CRC-16/CCITT-FALSE.
 * Coupling:
 *   - No dependency on Angular or backend services (pure TypeScript utility).
 * Cohesion: Functional. All functions parse and verify one EMVCo VietQR payload.
 */

export interface TlvNode {
  tag: string;
  length: number;
  value: string;
  label: string;
  children?: TlvNode[];
}

export interface ParsedVietQR {
  valid: boolean;
  error: string | null;
  raw: string;
  payloadFormat: string;
  initiationMethod: string;
  guid: string;
  bankBin: string;
  bankName: string;
  accountNumber: string;
  serviceCode: string;
  currencyCode: string;
  amount: number | null;
  countryCode: string;
  content: string;
  crcActual: string;
  crcExpected: string;
  crcValid: boolean;
  tlvNodes: TlvNode[];
}

const VIETQR_BANKS: Readonly<Record<string, string>> = {
  '970403': 'Sacombank',
  '970405': 'Agribank',
  '970406': 'DongA Bank',
  '970407': 'Techcombank',
  '970415': 'VietinBank',
  '970416': 'ACB',
  '970418': 'BIDV',
  '970422': 'MB Bank',
  '970423': 'TPBank',
  '970432': 'VPBank',
  '970436': 'Vietcombank',
  '970437': 'HDBank',
  '970441': 'VIB',
  '970443': 'SHB',
  '970448': 'OCB',
  '970454': 'BVBank',
};

const TOP_LEVEL_LABELS: Readonly<Record<string, string>> = {
  '00': 'Payload Format Indicator',
  '01': 'Point of Initiation Method',
  '38': 'NAPAS VietQR Account Info',
  '53': 'Transaction Currency',
  '54': 'Transaction Amount',
  '58': 'Country Code',
  '62': 'Additional Data Field',
  '63': 'CRC-16 Checksum',
};

const TAG38_LABELS: Readonly<Record<string, string>> = {
  '00': 'NAPAS GUID',
  '01': 'Beneficiary Organization',
  '02': 'Service Code',
};

const BENEFICIARY_LABELS: Readonly<Record<string, string>> = {
  '00': 'Acquirer Bank BIN',
  '01': 'Account Number',
};

const TAG62_LABELS: Readonly<Record<string, string>> = {
  '01': 'Bill Number',
  '05': 'Reference Label',
  '08': 'Purpose of Transaction',
};

const utf8Encoder = new TextEncoder();
const utf8Decoder = new TextDecoder();

/** Computes CRC-16/CCITT-FALSE (poly 0x1021, init 0xFFFF) over UTF-8 bytes as 4 uppercase hex digits. */
export function crc16CcittFalse(input: string): string {
  const bytes = utf8Encoder.encode(input);
  let crc = 0xffff;
  for (const byte of bytes) {
    crc ^= byte << 8;
    for (let i = 0; i < 8; i++) {
      crc = (crc & 0x8000) !== 0 ? ((crc << 1) ^ 0x1021) : crc << 1;
      crc &= 0xffff;
    }
  }
  return crc.toString(16).toUpperCase().padStart(4, '0');
}

/** Parses an EMVCo TLV byte stream into a flat array of tag-length-value nodes. */
export function parseTlv(raw: string, labels: Readonly<Record<string, string>> = {}): TlvNode[] {
  const bytes = utf8Encoder.encode(raw);
  const nodes: TlvNode[] = [];
  let offset = 0;

  while (offset < bytes.length) {
    if (offset + 4 > bytes.length) {
      throw new Error(`Truncated TLV header at byte offset ${offset}.`);
    }
    const tag = utf8Decoder.decode(bytes.subarray(offset, offset + 2));
    const lenText = utf8Decoder.decode(bytes.subarray(offset + 2, offset + 4));
    if (!/^\d{2}$/.test(lenText)) {
      throw new Error(`Invalid TLV length "${lenText}" for tag ${tag}.`);
    }
    const length = Number(lenText);
    const valueStart = offset + 4;
    const valueEnd = valueStart + length;
    if (valueEnd > bytes.length) {
      throw new Error(`TLV tag ${tag} declares ${length} bytes, exceeding remaining payload.`);
    }
    const value = utf8Decoder.decode(bytes.subarray(valueStart, valueEnd));
    nodes.push({
      tag,
      length,
      value,
      label: labels[tag] ?? `Tag ${tag}`,
    });
    offset = valueEnd;
  }

  return nodes;
}

/** Decodes and validates a standard EMVCo / NAPAS 247 VietQR string from raw qrData. */
export function parseVietQR(qrData: string): ParsedVietQR {
  const raw = (qrData ?? '').trim();
  const base: ParsedVietQR = {
    valid: false,
    error: null,
    raw,
    payloadFormat: '',
    initiationMethod: '',
    guid: '',
    bankBin: '',
    bankName: '',
    accountNumber: '',
    serviceCode: '',
    currencyCode: '',
    amount: null,
    countryCode: '',
    content: '',
    crcActual: '',
    crcExpected: '',
    crcValid: false,
    tlvNodes: [],
  };

  if (!raw) {
    return { ...base, error: 'QR payload is empty.' };
  }

  try {
    const topNodes = parseTlv(raw, TOP_LEVEL_LABELS);
    const findTag = (nodes: TlvNode[], tag: string) => nodes.find((n) => n.tag === tag);

    // Verify CRC-16 (Tag 63 must be the final 4-char checksum field)
    const lastNode = topNodes[topNodes.length - 1];
    if (!lastNode || lastNode.tag !== '63' || lastNode.length !== 4) {
      return { ...base, tlvNodes: topNodes, error: 'Missing or invalid trailing CRC-16 field (Tag 63).' };
    }
    const crcActual = lastNode.value.toUpperCase();
    const crcInput = raw.slice(0, raw.length - 4);
    const crcExpected = crc16CcittFalse(crcInput);
    const crcValid = crcActual === crcExpected;

    const payloadFormat = findTag(topNodes, '00')?.value ?? '';
    const initiationMethod = findTag(topNodes, '01')?.value ?? '';
    const currencyCode = findTag(topNodes, '53')?.value ?? '';
    const amountRaw = findTag(topNodes, '54')?.value ?? '';
    const countryCode = findTag(topNodes, '58')?.value ?? '';

    let amount: number | null = null;
    if (amountRaw) {
      const parsedAmount = Number(amountRaw);
      if (Number.isFinite(parsedAmount) && parsedAmount > 0) {
        amount = parsedAmount;
      }
    }

    // Parse Tag 38 (NAPAS VietQR Merchant Account Information)
    let guid = '';
    let bankBin = '';
    let accountNumber = '';
    let serviceCode = '';
    const tag38 = findTag(topNodes, '38');
    if (tag38) {
      const sub38 = parseTlv(tag38.value, TAG38_LABELS);
      tag38.children = sub38;
      guid = findTag(sub38, '00')?.value ?? '';
      serviceCode = findTag(sub38, '02')?.value ?? '';
      const beneficiary = findTag(sub38, '01');
      if (beneficiary) {
        const subBeneficiary = parseTlv(beneficiary.value, BENEFICIARY_LABELS);
        beneficiary.children = subBeneficiary;
        bankBin = findTag(subBeneficiary, '00')?.value ?? '';
        accountNumber = findTag(subBeneficiary, '01')?.value ?? '';
      }
    }

    // Parse Tag 62 (Additional Data Field -> 08 Purpose of Transaction)
    let content = '';
    const tag62 = findTag(topNodes, '62');
    if (tag62) {
      const sub62 = parseTlv(tag62.value, TAG62_LABELS);
      tag62.children = sub62;
      content = findTag(sub62, '08')?.value ?? '';
    }

    const bankName = VIETQR_BANKS[bankBin] ?? (bankBin ? `Bank BIN ${bankBin}` : 'Unknown bank');

    let error: string | null = null;
    if (!crcValid) {
      error = `CRC-16 mismatch: expected ${crcExpected}, found ${crcActual}.`;
    } else if (guid !== 'A000000727') {
      error = `Unsupported VietQR GUID "${guid || '(missing)'}". Expected A000000727 (NAPAS).`;
    } else if (!bankBin || !accountNumber) {
      error = 'Missing beneficiary bank BIN or account number in Tag 38.';
    } else if (currencyCode !== '704') {
      error = `Unsupported currency code "${currencyCode}". Expected 704 (VND).`;
    } else if (amount === null) {
      error = 'Missing or invalid transaction amount in Tag 54.';
    }

    return {
      valid: error === null,
      error,
      raw,
      payloadFormat,
      initiationMethod,
      guid,
      bankBin,
      bankName,
      accountNumber,
      serviceCode,
      currencyCode,
      amount,
      countryCode,
      content,
      crcActual,
      crcExpected,
      crcValid,
      tlvNodes: topNodes,
    };
  } catch (err) {
    return {
      ...base,
      error: err instanceof Error ? err.message : 'Unable to parse VietQR TLV payload.',
    };
  }
}

export function resolveVietQRBankName(bankBin: string): string {
  return VIETQR_BANKS[bankBin] ?? (bankBin ? `Bank BIN ${bankBin}` : 'Unknown bank');
}
