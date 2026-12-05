package mpq.compression.huffman;
import static mpq.compression.huffman.Huffman.*;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Map.Entry;
import java.util.TreeMap;

	public  class Node {
		public Node parent;
		public final Node[] child = new Node[2];
		public Node next;
		public Node prev;
		public int value;
		public int probability;
		
		public void treeSwap(Node with){
			Node temp;
			
			if( parent == with.parent ){
				temp = parent.child[0];
				parent.child[0] = parent.child[1];
				parent.child[1] = temp;
			}else{
				if( with.parent.child[0] == with ) with.parent.child[0] = this;
				else with.parent.child[1] = this;
				if( this.parent.child[0] == this ) this.parent.child[0] = with;
				else this.parent.child[1] = with;
			}

			temp = parent;
			parent = with.parent;
			with.parent = temp;
		}
		
		public void insertAfter(Node where){
			prev = where;
			next = where.next;
			where.next = this;
			next.prev = this;
		}
		
		public void listSwap(Node with){
			if( next == with ){
				next = with.next;
				with.next = this;
				with.prev = prev;
				prev = with;
				
				with.prev.next = with;
				next.prev = this;
			}else if( prev == with ){
				prev = with.prev;
				with.prev = this;
				with.next = next;
				next = with;
				
				with.next.prev = with;
				prev.next = this;
			}else{
				Node temp = prev;
				prev = with.prev;
				with.prev = temp;
				
				temp = next;
				next = with.next;
				with.next = temp;
				
				prev.next = this;
				next.prev = this;
				
				with.prev.next = with;
				with.next.prev = with;
			}			
		}
		
		public void newList(){
			prev = next = this;
		}
		
		public Node removeFromList(){
			if( this == next ) return null;
			
			prev.next = next;
			next.prev = prev;
			
			return next;
		}
		
		public void joinList(Node list){
			Node tail = prev;
			
			prev = list.prev;
			prev.next = this;
			
			list.prev = tail;
			tail.next = list;
		}
	}
