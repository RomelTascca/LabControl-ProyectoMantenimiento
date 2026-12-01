import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter, RouterOutlet } from '@angular/router';

import { describe, beforeEach, it, expect } from 'vitest';

import { App } from './app';

describe('App', () => {

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        provideRouter([])
      ]
    }).compileComponents();
  });

  it('crea la aplicación y su contenedor de navegación', () => {
    const fixture = TestBed.createComponent(App);

    fixture.detectChanges();

    expect(fixture.componentInstance).toBeTruthy();

    const outlet = fixture.debugElement.query(
      By.directive(RouterOutlet)
    );

    expect(outlet).not.toBeNull();
  });
});