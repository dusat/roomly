export const parseLocalDateTime = (input: string): Date | null => {
    const normalized = input.includes("T") ? input : input.replace(" ", "T");
    const match = normalized.match(/^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})(?::(\d{2}))?$/);
    if (!match) return null;
    const [, year, month, day, hour, minute, second] = match;
    const date = new Date(
        Number(year),
        Number(month) - 1,
        Number(day),
        Number(hour),
        Number(minute),
        Number(second ?? "0"),
        0
    );
    return Number.isNaN(date.getTime()) ? null : date;
};

export const formatForUi = (value: string | null, locale: string): string => {
    if (!value) return "";
    const parsed = parseLocalDateTime(value);
    if (!parsed) return value;

    return new Intl.DateTimeFormat(locale, {
        year: "numeric",
        month: "numeric",
        day: "numeric",
        hour: "2-digit",
        minute: "2-digit",
    }).format(parsed);
};

export const formatForBackend = (d: Date): string => {
    const pad = (n: number) => String(n).padStart(2, "0");
    const yyyy = d.getFullYear();
    const mm = pad(d.getMonth() + 1);
    const dd = pad(d.getDate());
    const hh = pad(d.getHours());
    const mi = pad(d.getMinutes());
    const ss = "00";
    return `${yyyy}-${mm}-${dd}T${hh}:${mi}:${ss}`;
};

export const normalizePickerValueToBackend = (value: string): string => {
    const parsedDate = parseLocalDateTime(value);
    return parsedDate ? formatForBackend(parsedDate) : value;
};