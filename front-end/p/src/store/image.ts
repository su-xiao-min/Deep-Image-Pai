import { defineStore } from 'pinia';

export interface Image {
  image_id: string;
  metadata: {[key: string]: any};
  ocr_result: string;
  url?: string;
}

export interface SearchParams {
  keyword?: string;
  tags?: string[];
  time?: string;
  page?: number;
  size?: number;
}

export const useImageStore = defineStore('image', {
  state: () => ({
    images: [] as Image[],
    currentImage: null as Image | null,
    searchParams: {} as SearchParams,
    total: 0,
    loading: false
  }),
  
  actions: {
    // 设置图片列表
    setImages(images: Image[]) {
      this.images = images;
    },
    
    // 添加图片
    addImage(image: Image) {
      this.images.push(image);
    },
    
    // 删除图片
    removeImage(imageId: string) {
      this.images = this.images.filter(image => image.image_id !== imageId);
    },
    
    // 设置当前图片
    setCurrentImage(image: Image) {
      this.currentImage = image;
    },
    
    // 设置搜索参数
    setSearchParams(params: SearchParams) {
      this.searchParams = params;
    },
    
    // 设置总数
    setTotal(total: number) {
      this.total = total;
    },
    
    // 设置加载状态
    setLoading(loading: boolean) {
      this.loading = loading;
    }
  }
});