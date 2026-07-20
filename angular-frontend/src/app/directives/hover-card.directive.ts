import { Directive, ElementRef, HostListener, Renderer2, Input } from '@angular/core';

@Directive({
  selector: '[appHoverCard]'
})
export class HoverCardDirective {
  @Input() appHoverScale: string = '1.02';

  constructor(private el: ElementRef, private renderer: Renderer2) {
    // Initial shadow settings
    this.renderer.setStyle(this.el.nativeElement, 'transition', 'all 0.3s ease');
  }

  @HostListener('mouseenter') onMouseEnter() {
    this.renderer.setStyle(this.el.nativeElement, 'transform', `scale(${this.appHoverScale})`);
    this.renderer.setStyle(this.el.nativeElement, 'box-shadow', '0 12px 24px rgba(46, 196, 182, 0.15)');
    this.renderer.setStyle(this.el.nativeElement, 'border-color', '#2ec4b6');
  }

  @HostListener('mouseleave') onMouseLeave() {
    this.renderer.setStyle(this.el.nativeElement, 'transform', 'scale(1)');
    this.renderer.setStyle(this.el.nativeElement, 'box-shadow', '0 4px 20px rgba(0, 0, 0, 0.04)');
    this.renderer.setStyle(this.el.nativeElement, 'border-color', 'transparent');
  }
}
