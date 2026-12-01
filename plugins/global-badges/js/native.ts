import { callNativeMethod } from '@valenced/modules/native'

/** `file://` URI of a still of the image's first frame, made natively and cached. Resolves to `ERR:` and why if it can't be made. */
export function stillOf(url: string) {
	return callNativeMethod('wolfie.global-badges.still', [url])
}

declare module '@valenced/modules/native' {
	interface NativeMethods {
		'wolfie.global-badges.still': [[url: string], string]
	}
}
