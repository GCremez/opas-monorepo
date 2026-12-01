import { ImageManipulator, SaveFormat } from 'expo-image-manipulator';

/** Longest side sent to OCR. Plenty for letter text; keeps uploads far below Textract's 10 MB. */
export const MAX_IMAGE_SIDE = 2048;

/**
 * Every photo goes up as a JPEG of at most 2048 px on its longest side. Phone cameras
 * produce 12–50 MP images and galleries hold HEIC and WebP, which OCR or the server
 * can't read; a plain, smaller JPEG uploads faster and always works.
 */
export async function prepareImageForUpload(uri: string): Promise<{ uri: string; contentType: 'image/jpeg' }> {
  const context = ImageManipulator.manipulate(uri);
  const original = await context.renderAsync();
  const longest = Math.max(original.width, original.height);
  let image = original;
  if (longest > MAX_IMAGE_SIDE) {
    const resizeContext = ImageManipulator.manipulate(uri);
    resizeContext.resize(
      original.width >= original.height ? { width: MAX_IMAGE_SIDE, height: null } : { width: null, height: MAX_IMAGE_SIDE }
    );
    image = await resizeContext.renderAsync();
  }
  const saved = await image.saveAsync({ format: SaveFormat.JPEG, compress: 0.8 });
  return { uri: saved.uri, contentType: 'image/jpeg' };
}

/** A file name that matches the JPEG it now is. */
export function jpegName(name: string): string {
  return name.replace(/\.[A-Za-z0-9]+$/, '') + '.jpg';
}
