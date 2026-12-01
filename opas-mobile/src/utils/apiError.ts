/** The `code` property of a ProblemDetail error from the Opas API, if any. */
export function apiErrorCode(e: unknown): string | undefined {
  const code = (e as { response?: { data?: { code?: unknown } } })?.response?.data?.code;
  return typeof code === 'string' ? code : undefined;
}

/** The server refused the password as too common or found in a data breach. */
export const isWeakPassword = (e: unknown) => apiErrorCode(e) === 'weak_password';
