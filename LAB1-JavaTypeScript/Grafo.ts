class Grafo<T>{
    nodi:Array<Nodo>;
    archi:Array<Arco>;

    constructor(pnodi:Array<Nodo>,parchi:Array<Arco>){
        this.nodi=pnodi;
        this.archi=parchi;
    }

    matrAdj():number[][]{
        let result:number[][]=new Array<number[]>(this.nodi.length);
        for (let i=0;i<this.archi.length;i++){
            let a=this.nodi.findIndex((nodos:Nodo)=>nodos.label===this.archi[i].a.label)
            let da=this.nodi.findIndex((nodos:Nodo)=>nodos.label===this.archi[i].da.label)
            result[a][da]=1
        }
        return result;

    }

    matrInc():number[][]{
        let result:number[][]=new Array<number[]>(this.archi.length);
        for (let i=0;i<this.archi.length;i++){
            let a=this.nodi.findIndex((nodos:Nodo)=>nodos.label===this.archi[i].a.label)
            result[i][a]=1
            let da=this.nodi.findIndex((nodos:Nodo)=>nodos.label===this.archi[i].da.label)
            result[i][da]=-1
        }
        return result;

    }

}

class Nodo{
    label:any
    constructor(plabel:any){
        this.label=plabel
    }

}

class Arco{
    da: Nodo;
    a: Nodo;
    constructor(pda:Nodo,pa:Nodo){
        this.da=pda;
        this.a=pa;
    }
}