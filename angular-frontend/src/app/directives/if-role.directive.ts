import { Directive, Input, TemplateRef, ViewContainerRef, OnDestroy } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { Subscription } from 'rxjs';

@Directive({
  selector: '[appIfRole]'
})
export class IfRoleDirective implements OnDestroy {
  private hasView = false;
  private targetRole!: string;
  private sub: Subscription;

  constructor(
    private templateRef: TemplateRef<any>,
    private viewContainer: ViewContainerRef,
    private authService: AuthService
  ) {
    // Listen to current user changes reactively (topic 18)
    this.sub = this.authService.currentUser$.subscribe(user => {
      this.updateView(user);
    });
  }

  @Input() set appIfRole(role: string) {
    this.targetRole = role;
    this.updateView(this.authService.currentUserValue);
  }

  private updateView(user: any) {
    const isAuthorized = user && user.role === this.targetRole;

    if (isAuthorized && !this.hasView) {
      this.viewContainer.createEmbeddedView(this.templateRef);
      this.hasView = true;
    } else if (!isAuthorized && this.hasView) {
      this.viewContainer.clear();
      this.hasView = false;
    }
  }

  ngOnDestroy() {
    if (this.sub) {
      this.sub.unsubscribe();
    }
  }
}
