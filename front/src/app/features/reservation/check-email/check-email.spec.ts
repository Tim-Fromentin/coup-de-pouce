import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { CheckEmail } from './check-email';

describe('CheckEmail', () => {
  let component: CheckEmail;
  let fixture: ComponentFixture<CheckEmail>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CheckEmail],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(CheckEmail);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
