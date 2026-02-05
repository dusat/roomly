export interface SearchCriteria {
    from: string;
    to: string;
    persons?: number;
}

export interface DraftRange {
    from: string | null;
    to: string | null;
}