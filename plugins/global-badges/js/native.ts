import { callNativeMethod } from '@valenced/modules/native'

/** Path of a still of the image's first frame, made natively and cached. Resolves to null if it can't be made. */
export function stillOf(url: string) {
	return callNativeMethod('wolfie.global-badges.still', [url])
}

declare module '@valenced/modules/native' {
	interface NativeMethods {
		'wolfie.global-badges.still': [[url: string], string | null]
	}
}
