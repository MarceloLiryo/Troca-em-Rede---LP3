import {
  afterNextRender,
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  signal,
  viewChild,
} from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

const CHAVE_ABERTURA = 'troca-em-rede:vag-saiyajin:apresentado';
let aberturaApresentada = false;

@Component({
  selector: 'app-video-abertura',
  imports: [MatButtonModule, MatIconModule],
  templateUrl: './video-abertura.html',
  styleUrl: './video-abertura.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class VideoAbertura {
  private readonly cartao = viewChild.required<ElementRef<HTMLDialogElement>>('cartao');
  private readonly video = viewChild.required<ElementRef<HTMLVideoElement>>('video');
  protected readonly acaoAudio = signal<'ativar' | 'reproduzir' | null>(null);

  constructor() {
    afterNextRender(() => {
      if (aberturaApresentada) {
        return;
      }

      aberturaApresentada = true;
      try {
        if (localStorage.getItem(CHAVE_ABERTURA) === '1') {
          return;
        }
        localStorage.setItem(CHAVE_ABERTURA, '1');
      } catch {
        // Sem acesso ao armazenamento, a marca em memória cobre a navegação na aba.
      }

      void this.reproduzir(true);
    });
  }

  protected async reproduzir(automatico = false): Promise<void> {
    const cartao = this.cartao().nativeElement;
    const video = this.video().nativeElement;
    if (!cartao.open) {
      cartao.showModal();
    }

    this.acaoAudio.set(null);
    video.currentTime = 0;
    video.muted = false;
    try {
      await video.play();
    } catch (erro) {
      if (!(erro instanceof DOMException) || erro.name !== 'NotAllowedError' || !cartao.open) {
        return;
      }

      if (automatico) {
        video.muted = true;
        try {
          await video.play();
          if (cartao.open && video.muted) {
            this.acaoAudio.set('ativar');
          }
          return;
        } catch {
          if (!cartao.open || !video.muted) {
            return;
          }
          video.muted = false;
        }
      }

      this.acaoAudio.set('reproduzir');
    }
  }
}
