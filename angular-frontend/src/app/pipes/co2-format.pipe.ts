import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'co2Format'
})
export class Co2FormatPipe implements PipeTransform {
  transform(value: number | undefined | null, decimals: number = 2): string {
    if (value === undefined || value === null) {
      return '0.00 kg CO₂';
    }
    const formatted = Number(value).toFixed(decimals);
    return `${formatted} kg CO₂ 🌿`;
  }
}
