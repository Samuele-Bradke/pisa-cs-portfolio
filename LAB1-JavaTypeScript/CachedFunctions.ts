class CachedFunction<T,U>{
    #f:Function;
    #cache_limit:number;
    #cache:Map<T,[U,number]> = new Map<T,[U,number]>();

    constructor(f:Function,cache_limit:number){
        this.#f = f;
        this.#cache_limit = cache_limit;
    }

    get_cache(v:T): [U,number]|undefined{
        if (!this.#cache.has(v)){
            return undefined;
        }
        return this.#cache.get(v)!;
    }

    get_value(v:T): U{
        let val:U;
        let count:number
        if (!this.#cache.has(v)){
            this.#cache.set(v,[this.#f(v),0]);
            [val, count] = this.#cache.get(v)!;
        } else {
            [val, count] = this.#cache.get(v)!;
            this.#cache.set(v,[val,count+1]);
            if (count+1 > this.#cache_limit){
                this.#cache.set(v,[this.#f(v),0]);
            }
        }
        return val;
    }
}

class CachedNumericFunction extends CachedFunction<number,number>{
    constructor(f:Function,cache_limit:number){
        super(f,cache_limit);
    }
}



let f: (x:number)=>string = (x) => (x + " " + x)
let cf: CachedFunction<number,string> = new CachedFunction(f,2)
console.log(cf.get_value(3),"3 3")
console.log(cf.get_cache(3),["3 3",0])
cf.get_value(3)
console.log(cf.get_cache(3),["3 3",1])
cf.get_value(3)
console.log(cf.get_cache(3),["3 3",2])
cf.get_value(3)
console.log(cf.get_cache(3),["3 3",0])
