// Normalizes backend date strings that might omit timezone information.
export function parseServerDate(value?: string | null): number | null {
    if (!value) return null;

    const hasTimezone = /([zZ]|[+-]\d{2}:?\d{2})$/.test(value);
    const localTimestamp = Date.parse(value);

    if (hasTimezone) {
        return Number.isNaN(localTimestamp) ? null : localTimestamp;
    }

    const utcTimestamp = Date.parse(`${value}Z`);
    const utcValid = !Number.isNaN(utcTimestamp);
    const localValid = !Number.isNaN(localTimestamp);

    if (utcValid && localValid) {
        const now = Date.now();
        return Math.abs(now - utcTimestamp) < Math.abs(now - localTimestamp)
            ? utcTimestamp
            : localTimestamp;
    }

    if (utcValid) return utcTimestamp;
    if (localValid) return localTimestamp;
    return null;
}
