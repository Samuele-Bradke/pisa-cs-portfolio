class QTNode {
    #point
    #children

    constructor(p){
        this.#point=p
        this.#children=[]
    }

    add(n){
        if (n.#point[0]<this.#point[0]){
            if (n.#point[1]<this.#point[1]){
                if (this.#children[3]) this.#children[3].add(n)
                else this.#children[3]=n
            } else {
                if (this.#children[2]) this.#children[2].add(n)
                else this.#children[2]=n
            }
        } else {
            if (n.#point[1]<this.#point[1]){
                if (this.#children[4]) this.#children[4].add(n)
                else this.#children[4]=n
            } else {
                if (this.#children[1]) this.#children[1].add(n)
                else this.#children[1]=n
            }
        }
    }

    find(p){
        if (this.#point[0]==p[0] && this.#point[1]==p[1]) return this
        if (p[0]<this.#point[0]){
            if (p[1]<this.#point[1]){
                if (this.#children[3]) return this.#children[3].find(p)
                else return null
            } else {
                if (this.#children[2]) return this.#children[2].find(p)
                else return null
            }
        } else {
            if (p[1]<this.#point[1]){
                if (this.#children[4]) return this.#children[4].find(p)
                else return null
            } else {
                if (this.#children[1]) return this.#children[1].find(p)
                else return null
            }
        }
    }

    get maxd(){
        var d=0
        for (var i=1; i<=4; i++){
            if (this.#children[i]){
                var cd=this.#children[i].maxd
                if (cd>d) d=cd
            }
        }
        return d+1
    }

    get mind(){
        var d=0
        for (var i=1; i<=4; i++){
            if (this.#children[i]){
                var cd=this.#children[i].mind
                if (cd<d) d=cd
            }
        }
        return d+1
    }


}

class QTree {
    root;
    size;

    constructor(){
        this.root=null
        this.size=0
    }

    addPoint(p){
        if (!this.root) this.root=new QTNode(p)
        else this.root.add(new QTNode(p))
        this.size++
    }


}





console.log(typeof QTNode,"function")
console.log(typeof QTree,"function")


var n1=new QTNode([2,4]), n2=new QTNode([1,1])
n1.add(n2)
var n=n1.find([2,4])
console.log(n,n1)


var n1=new QTNode([2,4]), n2=new QTNode([1,1])
n1.add(n2)
console.log(n1.children[3].point)
var n=n1.find([1,1])
console.log(n,n2)
n=n1.find([5,6])
console.log(n,null)


var P=[
    [1,1], [2,2], [-5,0], [2,7], [1,-3], [2,2], [2,3], [-1,-4], [0,0],
    [5,-3], [-2,-4], [3,1]
]
var qt=new QTree()
for (var p of P) qt.addPoint(p)
console.log(qt.size,P.length)
console.log(qt.root.maxd,5)
console.log(qt.root.mind,1)
