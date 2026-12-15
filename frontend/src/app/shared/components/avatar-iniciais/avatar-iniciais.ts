import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

@Component({
  selector: 'app-avatar-iniciais',
  template: '{{ iniciais() }}',
  styleUrl: './avatar-iniciais.scss',
  host: { 'aria-hidden': 'true' },
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AvatarIniciais {
  readonly nome = input.required<string>();

  protected readonly iniciais = computed(() => {
    const partes = this.nome().normalize().trim().split(/\s+/);
    const primeira = Array.from(partes[0])[0] ?? '?';
    const ultima = partes.length > 1 ? Array.from(partes[partes.length - 1])[0] : '';
    return (primeira + ultima).toLocaleUpperCase('pt-BR');
  });
}
