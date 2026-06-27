export function getSelectValue(event: Event): string {
  return (event.target as HTMLSelectElement).value
}
