import { apiClient } from './client';

export type ReportTarget = 'decode' | 'draft';
export type ReportReason = 'incorrect' | 'offensive' | 'unsafe' | 'other';

/**
 * "Report this answer" (Google Play AI-Generated Content policy). Sends only the
 * document ID, which output and a reason — never letter text.
 */
export async function reportAnswer(
  documentId: string,
  target: ReportTarget,
  reason: ReportReason,
  comment?: string
): Promise<void> {
  await apiClient.post(`/documents/${documentId}/feedback`, { target, reason, comment });
}
