import { apiClient } from './client';
import type { DraftLetter } from '../types';

interface DraftLetterRequest {
  tone: 'formal' | 'professional';
  includeOriginal: boolean;
}

export async function generateDraftLetter(
  documentId: string,
  request: DraftLetterRequest
): Promise<DraftLetter> {
  // Writing a full letter takes Claude well over the client's default 15 s, so allow
  // two minutes here; otherwise the app shows an error while the server finishes the draft.
  const { data } = await apiClient.post(`/documents/${documentId}/draft-letter`, request, { timeout: 120_000 });
  return data;
}

export async function listDraftLetters(documentId: string): Promise<DraftLetter[]> {
  const { data } = await apiClient.get(`/documents/${documentId}/draft-letter`);
  return data;
}
