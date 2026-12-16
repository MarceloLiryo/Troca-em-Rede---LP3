import {
  afterNextRender,
  ChangeDetectionStrategy,
  Component,
  ElementRef,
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

      this.reproduzir(true);
    });
  }

  protected reproduzir(silenciado: boolean): void {
    const video = this.video().nativeElement;
    this.cartao().nativeElement.showModal();
    video.currentTime = 0;
    video.muted = silenciado;
    void video.play().catch(() => {
      // Se o navegador bloquear a reprodução, os controles do vídeo permitem iniciá-la.
    });
  }
}
