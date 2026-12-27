import { keycloak } from '../auth/keycloak';

export const nomUtilisateur = (): string => keycloak.tokenParsed?.['preferred_username'] ?? '';

// alerte-service attend un numéro : on le calcule à partir de l'identifiant Keycloak (sub)
export function numeroUtilisateur(): number {
  let n = 0;
  for (const c of keycloak.tokenParsed?.sub ?? '') n = (n * 31 + c.charCodeAt(0)) % 1000000007;
  return n;
}
