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
  protected readonly aguardandoClique = signal(false);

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

      this.reproduzir();
    });
  }

  protected reproduzir(): void {
    const cartao = this.cartao().nativeElement;
    const video = this.video().nativeElement;
    if (!cartao.open) {
      this.aguardandoClique.set(false);
      cartao.showModal();
      video.currentTime = 0;
    }

    video.muted = false;
    void video.play().catch((erro: DOMException) => {
      if (erro.name === 'NotAllowedError' && cartao.open) {
        this.aguardandoClique.set(true);
      }
    });
  }
}
