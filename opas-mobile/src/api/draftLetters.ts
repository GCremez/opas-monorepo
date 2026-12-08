import { isAxiosError } from 'axios';
import { apiClient } from './client';
import type { DraftLetter } from '../types';

interface DraftLetterRequest {
  tone: 'formal' | 'professional';
  includeOriginal: boolean;
}

/** Why a draft failed, so the screen can say something more useful than "try again". */
export type DraftFailure = 'consent' | 'limit' | 'generic';

export function draftFailureReason(error: unknown): DraftFailure {
  const status = isAxiosError(error) ? error.response?.status : undefined;
  if (status === 403) return 'consent';
  if (status === 429) return 'limit';
  return 'generic';
}

const RECOVER_ATTEMPTS = 6;
const RECOVER_INTERVAL_MS = 5_000;

const sleep = (ms: number) => new Promise((resolve) => setTimeout(resolve, ms));

/**
 * The server saves a draft once Claude finishes, even when the app has stopped waiting
 * for the response (a timeout, a dropped mobile connection, a proxy closing a long
 * request). Look for a draft of this tone created since the request was sent before
 * reporting a failure.
 */
async function findDraftSince(documentId: string, tone: string, sinceMs: number): Promise<DraftLetter | null> {
  for (let attempt = 0; attempt < RECOVER_ATTEMPTS; attempt++) {
    try {
      const drafts = await listDraftLetters(documentId);
      // Allow for the phone's clock being a little ahead of the server's.
      const found = drafts.find((d) => d.tone === tone && Date.parse(d.createdAt) >= sinceMs - 60_000);
      if (found) return found;
    } catch {
      // Still offline or the server is busy: try again below.
    }
    if (attempt < RECOVER_ATTEMPTS - 1) await sleep(RECOVER_INTERVAL_MS);
  }
  return null;
}

export async function generateDraftLetter(
  documentId: string,
  request: DraftLetterRequest
): Promise<DraftLetter> {
  const sentAt = Date.now();
  try {
    // Writing a full letter takes Claude well over the client's default 15 s, so allow
    // two minutes here; otherwise the app shows an error while the server finishes the draft.
    const { data } = await apiClient.post(`/documents/${documentId}/draft-letter`, request, { timeout: 120_000 });
    return data;
  } catch (error) {
    // A 4xx is a real answer (no consent, daily limit, bad request): nothing to recover.
    const status = isAxiosError(error) ? error.response?.status : undefined;
    if (status !== undefined && status >= 400 && status < 500) throw error;
    const recovered = await findDraftSince(documentId, request.tone, sentAt);
    if (recovered) return recovered;
    throw error;
  }
}

export async function listDraftLetters(documentId: string): Promise<DraftLetter[]> {
  const { data } = await apiClient.get(`/documents/${documentId}/draft-letter`);
  return data;
}
